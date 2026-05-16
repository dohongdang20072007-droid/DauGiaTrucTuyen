package realtime;

import shared.dto.BidDTO;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Subject / Event-publisher – gửi sự kiện bid mới tới các observer đã đăng ký.
 * Thread-safe nhờ CopyOnWriteArrayList.
 */
public class AuctionNotifier {

    private static AuctionNotifier instance;

    private final List<AuctionObserver> observers = new CopyOnWriteArrayList<>();

    private AuctionNotifier() {}

    public static synchronized AuctionNotifier getInstance() {
        if (instance == null) {
            instance = new AuctionNotifier();
        }
        return instance;
    }

    public void register(AuctionObserver observer) {
        observers.add(observer);
    }

    public void unregister(AuctionObserver observer) {
        observers.remove(observer);
    }

    /**
     * Thông báo tới tất cả observer (thread-safe).
     */
    public void notifyObservers(String auctionId, BidDTO bidDTO) {
        for (AuctionObserver obs : observers) {
            obs.onBidUpdate(auctionId, bidDTO);
        }
    }
}

