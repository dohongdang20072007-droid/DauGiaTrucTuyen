package service;

import manager.AuctionManager;
import model.auction.Auction;
import enums.AuctionStatus;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.logging.Logger;

/**
 * Anti-sniping:
 * Nếu có bid trong X giây cuối thì gia hạn thêm Y giây.
 */
public class AntiSnipingService {

    private static final Logger logger = Logger.getLogger(AntiSnipingService.class.getName());

    /**
     * Giới hạn số lần gia hạn để tránh phiên bị kéo dài vô hạn.
     */
    private static final int MAX_EXTENSIONS = 10;

    /**
     * Đồng bộ với thời gian MySQL đang dùng NOW().
     * Nếu sau này cả hệ thống chuyển sang UTC thì đổi lại ZoneId.of("UTC").
     */
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    private final AuctionManager auctionManager;

    public AntiSnipingService() {
        this.auctionManager = AuctionManager.getInstance();
    }

    /**
     * Kiểm tra và gia hạn phiên nếu cần.
     *
     * @param auction phiên đấu giá
     * @param thresholdSec số giây cuối để kích hoạt gia hạn
     * @param extensionSec số giây được gia hạn thêm
     * @return true nếu đã gia hạn
     */
    public boolean checkAndExtend(Auction auction, long thresholdSec, long extensionSec) {
        if (auction == null) {
            logger.info("[AntiSniping] Bỏ qua vì auction null.");
            return false;
        }

        if (auction.getStatus() != AuctionStatus.RUNNING) {
            logger.info(String.format(
                    "[AntiSniping] Bỏ qua auction %s vì status=%s.",
                    auction.getId(),
                    auction.getStatus()
            ));
            return false;
        }

        if (auction.getEndTime() == null) {
            logger.info(String.format(
                    "[AntiSniping] Bỏ qua auction %s vì endTime null.",
                    auction.getId()
            ));
            return false;
        }

        if (auction.getAntiSnipingExtensions() >= MAX_EXTENSIONS) {
            logger.info(String.format(
                    "[AntiSniping] Auction %s đã đạt giới hạn gia hạn %d lần.",
                    auction.getId(),
                    MAX_EXTENSIONS
            ));
            return false;
        }

        LocalDateTime now = LocalDateTime.now(APP_ZONE);
        LocalDateTime endTime = auction.getEndTime();

        long secondsLeft = ChronoUnit.SECONDS.between(now, endTime);

        logger.info(String.format(
                "[AntiSniping] Check auction %s: now=%s, endTime=%s, secondsLeft=%d, threshold=%d, extension=%d, currentExtensions=%d",
                auction.getId(),
                now,
                endTime,
                secondsLeft,
                thresholdSec,
                extensionSec,
                auction.getAntiSnipingExtensions()
        ));

        if (secondsLeft <= 0) {
            logger.info(String.format(
                    "[AntiSniping] Không gia hạn auction %s vì đã hết hạn, secondsLeft=%d.",
                    auction.getId(),
                    secondsLeft
            ));
            return false;
        }

        if (secondsLeft > thresholdSec) {
            logger.info(String.format(
                    "[AntiSniping] Không gia hạn auction %s vì còn %ds > threshold %ds.",
                    auction.getId(),
                    secondsLeft,
                    thresholdSec
            ));
            return false;
        }

        try {
            auctionManager.extendAuction(auction, extensionSec);

            logger.info(String.format(
                    "[AntiSniping] Gia hạn auction %s thêm %ds. Còn %ds khi bid. EndTime mới=%s, extensions=%d.",
                    auction.getId(),
                    extensionSec,
                    secondsLeft,
                    auction.getEndTime(),
                    auction.getAntiSnipingExtensions()
            ));

            return true;

        } catch (Exception e) {
            logger.warning(String.format(
                    "[AntiSniping] Lỗi gia hạn auction %s: %s",
                    auction.getId(),
                    e.getMessage()
            ));
            return false;
        }
    }
}