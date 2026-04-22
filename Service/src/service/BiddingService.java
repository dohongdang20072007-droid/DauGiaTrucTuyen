package service;

import auction.Auction;
import user.Bidder;
import user.Role;
import user.User;

public class BiddingService {

    private final AuctionService auctionService;

    public BiddingService(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    public boolean placeBid(String auctionId, User user, double amount) {

        // lấy auction từ service
        Auction auction = auctionService.get(auctionId);

        // check user
        if (user == null || user.getRole() != Role.BIDDER || !user.isActive()) {
            throw new IllegalArgumentException("Người dùng không hợp lệ");
        }

        // ép kiểu an toàn
        Bidder bidder = (Bidder) user;

        // gọi đúng 1 nơi xử lý
        return auction.placeBid(bidder, amount);
    }
}