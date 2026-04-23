package bid;

import user.Bidder;
import auction.Auction;
import java.time.LocalDateTime;
import entity.Entity;
public class BidTransaction extends Entity {
    private final Bidder bidder; // người đặt
    private final Auction auction; // thuộc phiên nào
    private final double amount; // tiền cược
    private final LocalDateTime timestamp;// thời gian đặt cược

    public BidTransaction(String id,Bidder bidder, Auction auction, double amount) {
        super(id);
        this.bidder = bidder;
        this.auction = auction;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    public Bidder getBidder() { return bidder; }
    public Auction getAuction() { return auction; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
}