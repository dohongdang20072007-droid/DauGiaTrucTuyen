package bid;
import user.User;
import auction.Auction;
import java.time.LocalDateTime;
public class BidTransaction{
    private User bidder; // lưu người đặt
    private Auction auction; // thuộc phiên nào
    private double amount; // đặt bao nhiêu
    private LocalDateTime timestamp = LocalDateTime.now(); // thời gian đặt
    public BidTransaction (User bidder, Auction auction, double amount){
        this.bidder = bidder;
        this.auction = auction;
        this.amount = amount;
    }

    public User getBidder() {
        return bidder;
    }

    public Auction getAuction() {
        return auction;
    }

    public double getAmount() {
        return amount;
    }

    public void setBidder(User bidder) {
        this.bidder = bidder;
    }

    public void setAuction(Auction auction) {
        this.auction = auction;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}