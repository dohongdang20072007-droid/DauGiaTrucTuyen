package concurrency;

import model.auction.Auction;
import model.bid.BidTransaction;
import strategy.BidStrategy;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Điều phối nhiều request bid đồng thời – đảm bảo tính nhất quán.
 */
public class BidExecutor {

    private final AuctionLockRegistry lockRegistry;

    public BidExecutor() {
        this.lockRegistry = AuctionLockRegistry.getInstance();
    }

    /**
     * Thực thi bid an toàn với lock theo auctionId.
     *
     * @param strategy  chiến lược đặt giá (Normal / Auto)
     * @param auction   phiên đấu giá
     * @param bidderId  người đấu giá
     * @param amount    số tiền
     * @return BidTransaction đã được tạo
     */
    public BidTransaction execute(BidStrategy strategy, Auction auction,
                                  String bidderId, double amount) {
        ReentrantLock lock = lockRegistry.getLock(auction.getId());
        lock.lock();
        try {
            return strategy.execute(auction, bidderId, amount);
        } finally {
            lock.unlock();
        }
    }
}
