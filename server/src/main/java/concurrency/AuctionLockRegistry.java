package concurrency;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Quản lý lock theo auctionId – tránh race condition khi nhiều bid đến cùng lúc.
 * Singleton.
 */
public class AuctionLockRegistry {

    private static AuctionLockRegistry instance;

    private final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    private AuctionLockRegistry() {}

    public static synchronized AuctionLockRegistry getInstance() {
        if (instance == null) {
            instance = new AuctionLockRegistry();
        }
        return instance;
    }

    /** Trả về lock tương ứng với auctionId (tạo mới nếu chưa có). */
    public ReentrantLock getLock(String auctionId) {
        return lockMap.computeIfAbsent(auctionId, k -> new ReentrantLock(true));
    }

    /** Giải phóng lock khi phiên kết thúc để tránh memory leak. */
    public void removeLock(String auctionId) {
        lockMap.remove(auctionId);
    }
}
