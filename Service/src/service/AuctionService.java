package service;

import auction.Auction;
import auction.AuctionStatus;
import java.util.*;

public class AuctionService {

    private final Map<String, Auction> auctions = new HashMap<>();

    // tạo
    public void create(Auction auction) {
        if (auction == null || auction.getAuctionId() == null) {
            throw new IllegalArgumentException("Auction không hợp lệ");
        }

        if (auctions.containsKey(auction.getAuctionId())) {
            throw new IllegalArgumentException("ID đã tồn tại");
        }

        auctions.put(auction.getAuctionId(), auction);
    } //luu phien dau gia vao he thong

    // lấy 1 thong id
    public Auction get(String id) {
        Auction a = auctions.get(id);

        if (a == null) {
            throw new NoSuchElementException("Không tìm thấy auction: " + id);
        }

        return a;
    }

    // lấy all
    public List<Auction> getAll() {
        return new ArrayList<>(auctions.values());
    }

    // start
    public void start(String id) {
        Auction a = get(id);

        if (a.getStatus() != AuctionStatus.OPEN) {
            throw new IllegalStateException("Auction không ở trạng thái OPEN");
        }

        a.start();
    }

    // close
    public void close(String id) {
        Auction a = get(id);

        if (a.getStatus() != AuctionStatus.RUNNING) {
            throw new IllegalStateException("Auction chưa chạy");
        }

        a.close();
    }
}