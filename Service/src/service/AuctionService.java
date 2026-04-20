package service;

import auction.Auction;
import java.util.*;

public class AuctionService {

    // Nơi lưu tất cả phiên đấu giá (id → Auction)
    private Map<String, Auction> auctions = new HashMap<>();

    // 1. Tạo phiên đấu giá
    public void create(Auction auction) {
        auctions.put(auction.getAuctionId(), auction);
        System.out.println("Đã tạo auction: " + auction.getAuctionId());
    }

    // 2. Lấy 1 phiên đấu giá theo id
    public Auction get(String id) {
        return auctions.get(id);
    }

    // 3. Xem tất cả phiên đấu giá
    public List<Auction> getAll() {
        return new ArrayList<>(auctions.values());
    }

    // 4. Mở đấu giá
    public void start(String id) {
        Auction a = auctions.get(id);

        if (a == null) {
            System.out.println("Không tìm thấy auction");
            return;
        }

        a.start();
        System.out.println("Auction đã bắt đầu");
    }

    // 5. Đóng đấu giá
    public void close(String id) {
        Auction a = auctions.get(id);

        if (a == null) {
            System.out.println("Không tìm thấy auction");
            return;
        }

        a.close();
        System.out.println("Auction đã kết thúc");
    }
}