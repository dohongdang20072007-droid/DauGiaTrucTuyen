package manager;

import exception.AuctionNotFoundException;
import model.auction.Auction;
import realtime.AuctionNotifier;
import repository.AuctionRepository;
import shared.enums.AuctionStatus;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton quản lý vòng đời các phiên đấu giá đang chạy.
 *
 * Chuyển trạng thái:
 *   OPEN → RUNNING → FINISHED → PAID     (có winner)
 *                             → CANCELED  (không có bid)
 */
public class AuctionManager {

    private static final Logger logger = Logger.getLogger(AuctionManager.class.getName());

    // ── Singleton (double-checked locking) ───────────────────
    private static volatile AuctionManager instance;

    private AuctionManager() {}

    public static AuctionManager getInstance() {
        if (instance == null) {
            synchronized (AuctionManager.class) {
                if (instance == null) {
                    instance = new AuctionManager();
                }
            }
        }
        return instance;
    }

    // ── Dependencies (inject từ MainServer) ──────────────────
    private AuctionRepository auctionRepository;
    private AuctionNotifier   auctionNotifier;

    /** Gọi một lần duy nhất trong MainServer.java sau khi khởi tạo. */
    public void init(AuctionRepository auctionRepository, AuctionNotifier auctionNotifier) {
        this.auctionRepository = auctionRepository;
        this.auctionNotifier   = auctionNotifier;
    }

    // ── Scheduler ────────────────────────────────────────────
    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(4, r -> {
                Thread t = new Thread(r, "auction-scheduler");
                t.setDaemon(true);
                return t;
            });

    /** auctionId → ScheduledFuture task tự đóng phiên */
    private final Map<String, ScheduledFuture<?>> auctionTimers = new ConcurrentHashMap<>();

    // ── Vòng đời phiên ──────────────────────────────────────

    /** Chuyển sang OPEN và lưu DB. */
    public void openAuction(Auction auction) throws SQLException {
        auction.setStatus(AuctionStatus.OPEN);
        auctionRepository.save(auction);
        logger.info("Auction opened: " + auction.getId());
    }

    /** OPEN → RUNNING, lên lịch tự đóng phiên. */
    public void startAuction(String auctionId) throws SQLException {
        Auction auction = getAuctionOrThrow(auctionId);
        if (auction.getStatus() != AuctionStatus.OPEN) {
            throw new IllegalStateException(
                    "Auction phải ở trạng thái OPEN mới start được. Hiện tại: " + auction.getStatus());
        }
        auction.setStatus(AuctionStatus.RUNNING);
        auctionRepository.save(auction);
        scheduleAutoClose(auction);
        logger.info("Auction started: " + auctionId);
    }

    /**
     * Đóng phiên: RUNNING → FINISHED → PAID/CANCELED.
     * synchronized để tránh race condition với Anti-Sniping và scheduler.
     */
    public synchronized void closeAuction(String auctionId) throws SQLException {
        Auction auction = getAuctionOrThrow(auctionId);

        if (isTerminalStatus(auction.getStatus())) {
            logger.info("Auction đã đóng, bỏ qua: " + auctionId);
            return;
        }

        auction.setStatus(AuctionStatus.FINISHED);

        if (auction.getCurrentWinnerId() != null) {
            auction.setStatus(AuctionStatus.PAID);
            logger.info(String.format("Auction %s → PAID. Winner: %s | Giá: %.2f",
                    auctionId, auction.getCurrentWinnerId(), auction.getCurrentPrice()));
        } else {
            auction.setStatus(AuctionStatus.CANCELED);
            logger.info("Auction " + auctionId + " → CANCELED (không có bid nào).");
        }

        auctionRepository.save(auction);
        cancelTimer(auctionId);

        if (auctionNotifier != null) {
            auctionNotifier.notifyObservers(auctionId, null);
        }
    }

    /** Admin hủy phiên thủ công → CANCELED. */
    public synchronized void cancelAuction(String auctionId) throws SQLException {
        Auction auction = getAuctionOrThrow(auctionId);
        if (isTerminalStatus(auction.getStatus())) {
            throw new IllegalStateException("Auction đã kết thúc, không thể hủy.");
        }
        auction.setStatus(AuctionStatus.CANCELED);
        auctionRepository.save(auction);
        cancelTimer(auctionId);
        logger.info("Auction " + auctionId + " bị hủy bởi Admin.");
    }

    // ── Gia hạn (Anti-Sniping) ───────────────────────────────

    /**
     * Overload nhận Auction object (dùng bởi AntiSnipingService).
     * Cập nhật cả object lẫn DB, sau đó đặt lại timer.
     */
    public synchronized void extendAuction(Auction auction, long extraSeconds) throws SQLException {
        if (auction == null) return;
        if (auction.getStatus() != AuctionStatus.RUNNING) {
            logger.warning("Không thể gia hạn auction không ở RUNNING: " + auction.getId());
            return;
        }
        // Cập nhật object in-memory
        auction.extendEndTime(extraSeconds);
        // Lưu DB
        auctionRepository.save(auction);
        // Đặt lại timer
        cancelTimer(auction.getId());
        scheduleAutoClose(auction);

        logger.info(String.format("Auction %s gia hạn +%ds. Kết thúc mới: %s",
                auction.getId(), extraSeconds, auction.getEndTime()));
    }

    /**
     * Overload nhận auctionId (dùng bởi MainServer hoặc API).
     */
    public synchronized void extendAuction(String auctionId, long extraSeconds) throws SQLException {
        Auction auction = getAuctionOrThrow(auctionId);
        extendAuction(auction, extraSeconds);
    }

    /** Khôi phục các phiên RUNNING sau khi server restart. */
    public void restoreRunningAuctions() throws SQLException {
        if (auctionRepository == null) return;
        for (Auction auction : auctionRepository.findByStatus(AuctionStatus.RUNNING)) {
            scheduleAutoClose(auction);
            logger.info("Restored running auction: " + auction.getId());
        }
    }

    /** Tắt scheduler khi server shutdown. */
    public void shutdown() {
        logger.info("AuctionManager shutting down...");
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    // ── Private helpers ──────────────────────────────────────

    private void scheduleAutoClose(Auction auction) {
        long delaySeconds = Duration.between(LocalDateTime.now(), auction.getEndTime()).getSeconds();
        if (delaySeconds <= 0) {
            scheduler.execute(() -> {
                try { closeAuction(auction.getId()); }
                catch (Exception e) { logger.log(Level.SEVERE, "Error closing auction", e); }
            });
            return;
        }
        ScheduledFuture<?> future = scheduler.schedule(
                () -> {
                    try { closeAuction(auction.getId()); }
                    catch (Exception e) { logger.log(Level.SEVERE, "Error auto-closing auction " + auction.getId(), e); }
                },
                delaySeconds, TimeUnit.SECONDS
        );
        auctionTimers.put(auction.getId(), future);
        logger.info(String.format("Scheduled auto-close auction %s sau %ds.", auction.getId(), delaySeconds));
    }

    private void cancelTimer(String auctionId) {
        ScheduledFuture<?> existing = auctionTimers.remove(auctionId);
        if (existing != null) existing.cancel(false);
    }

    private Auction getAuctionOrThrow(String auctionId) throws SQLException {
        return auctionRepository.findById(auctionId)
                .orElseThrow(() -> new AuctionNotFoundException("Auction not found: " + auctionId));
    }

    private boolean isTerminalStatus(AuctionStatus status) {
        return status == AuctionStatus.FINISHED
                || status == AuctionStatus.PAID
                || status == AuctionStatus.CANCELED;
    }
}