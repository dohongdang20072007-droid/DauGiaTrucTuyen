package service;

import exception.AuctionNotFoundException;
import manager.AuctionManager;
import model.auction.Auction;
import model.item.Item;
import repository.AuctionRepository;
import repository.ItemRepository;
import shared.dto.AuctionDTO;
import shared.enums.AuctionStatus;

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
    private final AuctionManager auctionManager;


    public AuctionService(AuctionRepository auctionRepo, ItemRepository itemRepo) {
        this.auctionRepo = auctionRepo;
        this.itemRepo = itemRepo;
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

    public List<AuctionDTO> getAllAuctions() throws SQLException {
        return auctionRepo.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public AuctionDTO getAuction(String auctionId) throws SQLException {
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Không tìm thấy auction: " + auctionId));

        return toDTO(auction);
    }

    public List<AuctionDTO> getAuctionsByStatus(AuctionStatus status) throws SQLException {
        return auctionRepo.findByStatus(status)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public List<AuctionDTO> getAuctionsBySeller(String sellerId) throws SQLException {
        return auctionRepo.findBySellerId(sellerId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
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
                auction.getCurrentWinnerId(),
                auction.getCurrentWinnerId(),
                auction.getCurrentWinnerId(),
                auction.getStartTime(),
                auction.getEndTime(),
                auction.getStatus()
        );
    }
}
