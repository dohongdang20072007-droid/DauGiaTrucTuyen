package service;

import exception.AuctionNotFoundException;
import manager.AuctionManager;
import model.auction.Auction;
import model.item.Item;
import model.user.User;
import repository.AuctionRepository;
import repository.ItemRepository;
import repository.UserRepository;
import shared.dto.AuctionDTO;
import enums.AuctionStatus;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Logic tạo, sửa, xóa và truy vấn auction.
 */
public class AuctionService {
    private final AuctionRepository auctionRepo;
    private final ItemRepository itemRepo;
    private final UserRepository userRepo;
    private final AuctionManager auctionManager;


    public AuctionService(AuctionRepository auctionRepo, ItemRepository itemRepo) {
        this.auctionRepo = auctionRepo;
        this.itemRepo = itemRepo;
        this.userRepo = new UserRepository();
        this.auctionManager = AuctionManager.getInstance();
    }

    public AuctionDTO createAuction(String itemId,
                                    String sellerId,
                                    double startingPrice,
                                    LocalDateTime startTime,
                                    LocalDateTime endTime) throws SQLException {
        validateCreateAuction(itemId, sellerId, startingPrice, startTime, endTime);

        Auction auction = new Auction(itemId, sellerId, startingPrice, startTime, endTime);
        auctionRepo.save(auction);

        if (!startTime.isAfter(LocalDateTime.now())) {
            auctionManager.openAuction(auction);
        }

        return toDTO(auction);
    }

    public void deleteAuction(String auctionId) throws SQLException {
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Không tìm thấy auction: " + auctionId));

        if (auction.getStatus() == AuctionStatus.RUNNING) {
            throw new IllegalStateException("Không thể xóa phiên đang diễn ra.");
        }

        auctionRepo.delete(auctionId);
    }

    public void cancelAuction(String auctionId) throws SQLException {
        auctionManager.cancelAuction(auctionId);
    }

    public void closeExpiredAuctions() throws SQLException {
        List<Auction> expiredAuctions = auctionRepo.findExpiredOpenOrRunningAuctions(LocalDateTime.now());

        System.out.println("[AuctionService] closeExpiredAuctions called");
        System.out.println("[AuctionService] expired auctions found: " + expiredAuctions.size());

        for (Auction auction : expiredAuctions) {
            System.out.println("[AuctionService] closing expired auction: " + auction.getId());
            auctionRepo.updateStatus(auction.getId(), AuctionStatus.FINISHED);
        }
    }

    public List<AuctionDTO> getAllAuctions() throws SQLException {
        closeExpiredAuctions();
        return auctionRepo.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AuctionDTO getAuction(String auctionId) throws SQLException {
        closeExpiredAuctions();
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Không tìm thấy auction: " + auctionId));

        return toDTO(auction);
    }

    public List<AuctionDTO> getAuctionsByStatus(AuctionStatus status) throws SQLException {
        closeExpiredAuctions();
        return auctionRepo.findByStatus(status)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AuctionDTO> getAuctionsBySeller(String sellerId) throws SQLException {
        closeExpiredAuctions();
        return auctionRepo.findBySellerId(sellerId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AuctionDTO payAuction(String auctionId, String payerId) throws SQLException {
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Không tìm thấy auction: " + auctionId));

        // Validate: auction phải ở trạng thái FINISHED hoặc PAID
        if (auction.getStatus() != AuctionStatus.FINISHED && auction.getStatus() != AuctionStatus.PAID) {
            throw new IllegalStateException("Phiên đấu giá phải đã kết thúc để thanh toán.");
        }

        // Validate: currentWinnerId phải match payerId
        if (auction.getCurrentWinnerId() == null || auction.getCurrentWinnerId().isBlank()) {
            throw new IllegalStateException("Không có người thắng phiên đấu giá này.");
        }

        if (!auction.getCurrentWinnerId().equals(payerId)) {
            throw new IllegalArgumentException("Chỉ người thắng mới có thể thanh toán.");
        }

        // Nếu đã PAID, chỉ return auction mà không update
        if (auction.getStatus() == AuctionStatus.PAID) {
            return toDTO(auction);
        }

        // Update status thành PAID
        auctionRepo.updateStatus(auctionId, AuctionStatus.PAID);

        // Reload auction để lấy status mới nhất
        Auction updated = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Auction disappeared after payment."));

        return toDTO(updated);
    }

    private void validateCreateAuction(String itemId,
                                       String sellerId,
                                       double startingPrice,
                                       LocalDateTime startTime,
                                       LocalDateTime endTime) {
        if (itemId == null || itemId.isBlank()) {
            throw new IllegalArgumentException("itemId không được để trống.");
        }

        if (sellerId == null || sellerId.isBlank()) {
            throw new IllegalArgumentException("sellerId không được để trống.");
        }

        if (startingPrice <= 0) {
            throw new IllegalArgumentException("Giá khởi điểm phải lớn hơn 0.");
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Thời gian bắt đầu/kết thúc không được null.");
        }

        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Thời gian kết thúc phải sau thời gian bắt đầu.");
        }
    }

    private AuctionDTO toDTO(Auction auction) {
        String itemName = auction.getItemId();
        double startPrice = auction.getCurrentPrice();
        String winnerId = auction.getCurrentWinnerId();
        String winnerDisplay = resolveWinnerDisplay(winnerId);

        if (itemRepo != null) {
            try {
                Optional<Item> itemOpt = itemRepo.findById(auction.getItemId());

                if (itemOpt.isPresent()) {
                    Item item = itemOpt.get();
                    itemName = item.getName();
                    startPrice = item.getStartingPrice();
                }
            } catch (SQLException e) {
                System.err.println("[AuctionService] Không lấy được itemName: " + e.getMessage());
            }
        }

        return new AuctionDTO(
                auction.getId(),
                auction.getItemId(),
                itemName,
                auction.getSellerId(),
                startPrice,
                auction.getCurrentPrice(),
                winnerId,
                winnerDisplay,
                winnerDisplay,
                auction.getStartTime(),
                auction.getEndTime(),
                auction.getStatus()
        );
    }

    private String resolveWinnerDisplay(String winnerId) {
        if (winnerId == null || winnerId.isBlank()) {
            return winnerId;
        }

        try {
            Optional<User> userOpt = userRepo.findById(winnerId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                if (user.getUsername() != null && !user.getUsername().isBlank()) {
                    return user.getUsername();
                }
            }
        } catch (SQLException e) {
            System.err.println("[AuctionService] Không lấy được winner display: " + e.getMessage());
        }

        return winnerId;
    }
}
