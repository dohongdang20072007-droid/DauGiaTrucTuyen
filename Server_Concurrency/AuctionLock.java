package Concurrency;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class AuctionLock {
    private static final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();
// bảng: AuctionID -> lock, mỗi auction có 1 ổ khóa riêng
    public static ReentrantLock getLock(String auctionId) {
        if (!lockMap.containsKey(auctionId)) {
            lockMap.put(auctionId, new ReentrantLock());//Nếu auction này CHƯA có ổ khóa→ tạo ổ khóa mới
        }

        return lockMap.get(auctionId); // có rồi dùng lại lock đã tạo
    }
}

