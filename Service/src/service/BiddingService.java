package service;

import auction.Auction;
import user.Bidder;
import user.Role;
import user.User;
import bid.BidTransaction;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BiddingService {

    // Service dùng để lấy thông tin Auction
    private final AuctionService auctionService;

    // Danh sách lưu lịch sử các lần đặt giá
    private final List<BidTransaction> bidHistory = new ArrayList<>();

    // Constructor: inject AuctionService
    public BiddingService(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    // Hàm đặt giá
    public boolean placeBid(String auctionId, User user, double amount) {

        // Lấy auction theo id
        Auction auction = auctionService.get(auctionId);

        // Kiểm tra auction có tồn tại không
        if (auction == null) {
            throw new IllegalArgumentException("Auction không tồn tại");
        }

        // Kiểm tra user:
        // - phải là Bidder
        // - đúng role BIDDER
        // - tài khoản đang hoạt động
        if (!(user instanceof Bidder) || user.getRole() != Role.BIDDER || !user.isActive()) {
            throw new IllegalArgumentException("User không hợp lệ");
        }

        // Ép kiểu sang Bidder
        Bidder bidder = (Bidder) user;

        // Gọi method thread-safe trong Auction để cập nhật giá
        boolean success = auction.tryUpdateBid(bidder, amount);

        // Nếu đặt giá thành công → lưu vào lịch sử
        if (success) {
            BidTransaction bid = new BidTransaction(
                    UUID.randomUUID().toString(), // tạo id tự động
                    bidder,                       // người đặt
                    auction,                      // phiên đấu giá
                    amount                        // số tiền đặt
            );
            bidHistory.add(bid); // thêm vào danh sách lịch sử
        }

        // Trả về kết quả (true nếu thành công, false nếu fail)
        return success;
    }

    // Lấy toàn bộ lịch sử đặt giá
    public List<BidTransaction> getBidHistory() {
        return bidHistory;
    }
}