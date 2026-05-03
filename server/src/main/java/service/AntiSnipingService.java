package service;

import manager.AuctionManager;
import model.auction.Auction;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.logging.Logger;

/**
 * Anti-sniping:
 * Nếu có bid trong X giây cuối → gia hạn thêm Y giây.
 */
public class AntiSnipingService {

    private static final Logger logger = Logger.getLogger(AntiSnipingService.class.getName());
    private final AuctionManager auctionManager;

    public AntiSnipingService() {
        this.auctionManager = AuctionManager.getInstance();
    }

    /**
     * Kiểm tra và gia hạn phiên nếu cần.
     *
     * @param auction      phiên đấu giá (đã được reload từ DB sau bid)
     * @param thresholdSec số giây cuối để kích hoạt gia hạn (ví dụ: 30)
     * @param extensionSec số giây gia hạn thêm (ví dụ: 60)
     * @return true nếu đã gia hạn
     */
    public boolean checkAndExtend(Auction auction, long thresholdSec, long extensionSec) {
        if (auction == null) return false;
        if (auction.getStatus() != AuctionStatus.RUNNING) return false;

        long secondsLeft = ChronoUnit.SECONDS.between(LocalDateTime.now(), auction.getEndTime());
        if (secondsLeft <= 0 || secondsLeft > thresholdSec) return false;

        try {
            // Gọi overload nhận Auction object — cập nhật cả object lẫn DB và reset timer
            auctionManager.extendAuction(auction, extensionSec);
            logger.info(String.format("[AntiSniping] Gia hạn auction %s thêm %ds. Còn %ds khi bid.",
                    auction.getId(), extensionSec, secondsLeft));
            return true;
        } catch (Exception e) {
            logger.warning("[AntiSniping] Lỗi gia hạn auction " + auction.getId() + ": " + e.getMessage());
            return false;
        }
    }
}