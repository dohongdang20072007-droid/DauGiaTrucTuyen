package service;

import auction.Auction;
import user.Bidder;
import user.Role;
import user.User;

import java.util.HashMap;
import java.util.Map;

public class BiddingService {

    private final Map<String, Auction> auctionStore = new HashMap<>();

    public void registerAuction(Auction auction) {
        auctionStore.put(auction.getAuctionId(), auction);
    }

    public boolean placeBid(String auctionId, User user, double amount) {

        Auction auction = auctionStore.get(auctionId);

        if (auction == null) {
            throw new RuntimeException("Auction not found");
        }

        if (user.getRole() != Role.BIDDER || !user.isActive()) {
            throw new RuntimeException("User not allowed to bid");
        }

        synchronized (auction) {

            if (!auction.isOpen()) {
                System.out.println("Auction is not active");
                return false;
            }

            if (amount <= auction.getCurrentPrice()) {
                System.out.println("Bid must be higher than current price");
                return false;
            }

            auction.placeBid((Bidder) user, amount);
            return true;
        }
    }
}