package service;

import auction.Auction;
import user.Bidder;
import user.Role;
import user.User;

import java.util.HashMap;
import java.util.Map;

public class BiddingService {

    // Lưu các phiên đấu giá theo ID
    private final Map<String, Auction> auctionStore = new HashMap<>();

//them 1 phien dau gia vao he thong
    public void registerAuction(Auction auction) {
        auctionStore.put(auction.getAuctionId(), auction);
    }

    /**
     * Người dùng đặt giá vào phiên đấu giá
     *
     * @param auctionId mã phiên đấu giá
     * @param user người tham gia đấu giá
     * @param amount số tiền đặt giá
     * @return true nếu đặt giá thành công, false nếu thất bại
     */
    public boolean placeBid(String auctionId, User user, double amount) {

        // Tìm phiên đấu giá theo ID
        Auction auction = auctionStore.get(auctionId);

        // Kiểm tra xem phiên đấu giá có tồn tại không
        if (auction == null) {
            throw new RuntimeException("Không tìm thấy phiên đấu giá");
        }

        // Kiểm tra người dùng có phải người đấu giá hợp lệ không
        if (user.getRole() != Role.BIDDER || !user.isActive()) {
            throw new RuntimeException("Người dùng không được phép đặt giá");
        }

        // Đồng bộ để tránh nhiều người đặt giá cùng lúc gây lỗi
        synchronized (auction) {

            // Kiểm tra phiên đấu giá đã mở chưa
            if (!auction.isOpen()) {
                System.out.println("Phiên đấu giá chưa mở hoặc đã kết thúc");
                return false;
            }

            // Kiểm tra giá hợp lệ (phải cao hơn giá hiện tại)
            if (amount <= auction.getCurrentPrice()) {
                System.out.println("Giá phải cao hơn giá hiện tại");
                return false;
            }

            // Thực hiện đặt giá
            auction.placeBid((Bidder) user, amount);

            return true;
        }
    }
}