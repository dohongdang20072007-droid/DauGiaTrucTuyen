package service;

import concurrency.BidExecutor;
import exception.AuctionNotFoundException;
import model.auction.Auction;
import model.bid.BidTransaction;
import realtime.AuctionNotifier;
import repository.AuctionRepository;
import repository.BidRepository;
import shared.dto.BidDTO;
import strategy.BidStrategy;
import strategy.NormalBidStrategy;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * Validate bid, cập nhật currentPrice/currentWinner,
 * lưu bid history, anti-sniping, realtime notify.
 */
public class BiddingService {

    private static final Logger logger = Logger.getLogger(BiddingService.class.getName());

    private final AuctionRepository   auctionRepo;
    private final BidRepository       bidRepo;
    private final BidExecutor         bidExecutor;
    private final AntiSnipingService  antiSnipingService;
    private AutoBidService            autoBidService;  // optional

    public BiddingService(AuctionRepository auctionRepo, BidRepository bidRepo) {
        this.auctionRepo        = auctionRepo;
        this.bidRepo            = bidRepo;
        this.bidExecutor        = new BidExecutor();
        this.antiSnipingService = new AntiSnipingService();
    }

    public BiddingService(AuctionRepository auctionRepo,
                          BidRepository bidRepo,
                          AutoBidService autoBidService) {
        this(auctionRepo, bidRepo);
        this.autoBidService = autoBidService;
    }

    public void setAutoBidService(AutoBidService autoBidService) {
        this.autoBidService = autoBidService;
    }

    /** Đặt giá thủ công. */
    public BidDTO placeBid(String auctionId, String bidderId, double amount) throws SQLException {
        if (auctionId == null || auctionId.isBlank())
            throw new IllegalArgumentException("auctionId không được để trống.");
        if (bidderId == null || bidderId.isBlank())
            throw new IllegalArgumentException("bidderId không được để trống.");
        if (amount <= 0)
            throw new IllegalArgumentException("Số tiền đặt giá phải lớn hơn 0.");

        // Load auction từ DB
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Không tìm thấy auction: " + auctionId));

        // Thực thi bid có lock
        BidStrategy strategy = new NormalBidStrategy();
        BidTransaction tx = bidExecutor.execute(strategy, auction, bidderId, amount);

        // Lưu bid vào DB
        bidRepo.save(tx);

        // Cập nhật currentPrice và currentWinner trên DB
        auctionRepo.updateBidState(auctionId, tx.getAmount(), tx.getBidderId());

        // FIX: Reload auction để lấy endTime mới nhất trước khi check anti-sniping
        Auction freshAuction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Auction biến mất sau bid: " + auctionId));
        antiSnipingService.checkAndExtend(freshAuction, 30, 60);

        // Notify realtime
        BidDTO bidDTO = toDTO(tx);
        AuctionNotifier.getInstance().notifyObservers(auctionId, bidDTO);

        // Trigger auto-bid nếu có
        triggerAutoBidSafely(auctionId);

        return bidDTO;
    }

    /** Lấy lịch sử bid của một phiên. */
    public List<BidDTO> getBidHistory(String auctionId) throws SQLException {
        if (auctionId == null || auctionId.isBlank())
            throw new IllegalArgumentException("auctionId không được để trống.");
        return bidRepo.findByAuctionId(auctionId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // ── Private helpers ──────────────────────────────────────

    private void triggerAutoBidSafely(String auctionId) {
        if (autoBidService == null) return;
        try {
            autoBidService.triggerAutoBids(auctionId);
        } catch (Exception e) {
            logger.warning("[BiddingService] Auto-bid skipped: " + e.getMessage());
        }
    }

    private BidDTO toDTO(BidTransaction tx) {
        return new BidDTO(
                tx.getId(),
                tx.getAuctionId(),
                tx.getBidderId(),
                tx.getAmount(),
                tx.getBidTime()
        );
    }
}