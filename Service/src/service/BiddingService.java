package service;

import auction.Auction;
import user.Bidder;
import user.Role;
import user.User;
import auction.AuctionStatus;
public class BiddingService {

    private final AuctionService auctionService;

    public BiddingService(AuctionService auctionService) {
        this.auctionService = auctionService;
    }
    public boolean placeBid(String auctionId, User user, double amount) {

        Auction auction = auctionService.get(auctionId);

        if (auction == null) {
            throw new IllegalArgumentException("Auction không tồn tại");
        }

        if (!(user instanceof Bidder) || user.getRole() != Role.BIDDER || !user.isActive()) {
            throw new IllegalArgumentException("User không hợp lệ");
        }

        Bidder bidder = (Bidder) user;

        //  gọi atomic method
        return auction.tryUpdateBid(bidder, amount);}
    }
