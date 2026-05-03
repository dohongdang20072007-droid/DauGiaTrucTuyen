package service;

import concurrency.BidExecutor;
import exception.AuctionNotFoundException;
import model.auction.Auction;
import model.bid.AutoBid;
import model.bid.BidTransaction;
import realtime.AuctionNotifier;
import repository.AuctionRepository;
import repository.AutoBidRepository;
import repository.BidRepository;
import shared.dto.BidDTO;
import strategy.AutoBidStrategy;

import java.sql.SQLException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Xử lý auto-bidding với maxBid và increment.
 */
public class AutoBidService {

    private static final Logger logger = Logger.getLogger(AutoBidService.class.getName());

    private final AuctionRepository  auctionRepo;
    private final BidRepository      bidRepo;
    private final AutoBidRepository  autoBidRepo;
    private final BidExecutor        bidExecutor;
    private final AntiSnipingService antiSnipingService;

    public AutoBidService(AuctionRepository auctionRepo,
                          BidRepository bidRepo,
                          AutoBidRepository autoBidRepo) {
        this.auctionRepo        = auctionRepo;
        this.bidRepo            = bidRepo;
        this.autoBidRepo        = autoBidRepo;
        this.bidExecutor        = new BidExecutor();
        this.antiSnipingService = new AntiSnipingService();
    }

    /** Đăng ký cấu hình auto-bid cho một phiên. */
    public void registerAutoBid(String auctionId,
                                String bidderId,
                                double maxBid,
                                double increment) throws SQLException {
        if (auctionId == null || auctionId.isBlank())
            throw new IllegalArgumentException("auctionId không được để trống.");
        if (bidderId == null || bidderId.isBlank())
            throw new IllegalArgumentException("bidderId không được để trống.");
        if (maxBid <= 0)
            throw new IllegalArgumentException("maxBid phải lớn hơn 0.");
        if (increment <= 0)
            throw new IllegalArgumentException("increment phải lớn hơn 0.");

        AutoBid autoBid = new AutoBid(auctionId, bidderId, maxBid, increment);
        autoBidRepo.save(autoBid);
        triggerAutoBids(auctionId);
    }

    /**
     * Kích hoạt auto-bid cho một phiên sau khi có bid mới.
     * Nếu không có auto-bid hợp lệ thì im lặng (không phải lỗi).
     */
    public void triggerAutoBids(String auctionId) throws SQLException {
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Không tìm thấy auction: " + auctionId));

        List<AutoBid> autoBids = autoBidRepo.findByAuctionId(auctionId);
        if (autoBids.isEmpty()) return;

        AutoBidStrategy strategy = new AutoBidStrategy(autoBids);
        try {
            BidTransaction tx = bidExecutor.execute(strategy, auction, null, 0);
            bidRepo.save(tx);
            auctionRepo.updateBidState(auctionId, tx.getAmount(), tx.getBidderId());

            // FIX: Reload auction sau updateBidState để check anti-sniping với endTime mới nhất
            Auction freshAuction = auctionRepo.findById(auctionId)
                    .orElseThrow(() -> new AuctionNotFoundException("Auction biến mất sau auto-bid: " + auctionId));
            antiSnipingService.checkAndExtend(freshAuction, 30, 60);

            AuctionNotifier.getInstance().notifyObservers(auctionId, toDTO(tx));
        } catch (Exception e) {
            // Không có auto-bid hợp lệ là tình huống bình thường, log ở WARNING
            logger.warning("[AutoBidService] Không có auto-bid hợp lệ cho auction " + auctionId + ": " + e.getMessage());
        }
    }

    // ── Private helpers ──────────────────────────────────────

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
