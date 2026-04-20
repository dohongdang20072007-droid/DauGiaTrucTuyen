package service;

import auction.Auction;

import java.util.*;

public class AuctionService {

    private final Map<String, Auction> auctionRepo = new HashMap<>();

    public void createAuction(Auction auction) {
        auctionRepo.put(auction.getAuctionId(), auction);
    }

    public Auction getAuction(String id) {
        return auctionRepo.get(id);
    }

    public List<Auction> getAll() {
        return new ArrayList<>(auctionRepo.values());
    }

    public void startAuction(String id) {
        Auction a = auctionRepo.get(id);
        if (a != null) a.start();
    }

    public void closeAuction(String id) {
        Auction a = auctionRepo.get(id);
        if (a != null) a.close();
    }
}