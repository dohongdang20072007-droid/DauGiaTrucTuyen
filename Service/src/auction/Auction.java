package auction;

import user.Bidder; // 
import java.time.LocalDateTime;

public class Auction {
    private String auctionId;
    private String itemName;
    private double currentPrice;
    private Bidder highestBidder;
    private LocalDateTime endTime;
    private AuctionStatus status;

    public Auction(String auctionId, String itemName, double startPrice, LocalDateTime endTime) {
        this.auctionId = auctionId;
        this.itemName = itemName;
        this.currentPrice = startPrice;
        this.endTime = endTime;
        this.status = AuctionStatus.OPEN;
    }

    public boolean isOpen() {
        return status == AuctionStatus.RUNNING && LocalDateTime.now().isBefore(endTime);//Kiểm tra xem thời điểm hiện tại có nằm trước thời điểm kết thúc hay không
    }

    public synchronized boolean tryUpdateBid(Bidder bidder, double amount) {

        // check trạng thái + thời gian
        if (!isOpen()) {
            return false;
        }

        // check giá
        if (amount <= this.currentPrice) {
            return false;
        }

        // update
        this.currentPrice = amount;
        this.highestBidder = bidder;

        return true;
    }
    public void start() { this.status = AuctionStatus.RUNNING; }
    public void close() { this.status = AuctionStatus.FINISHED; }
    public double getCurrentPrice() { return currentPrice; }
    public Bidder getHighestBidder() { return highestBidder; }
    public String getAuctionId() { return auctionId; }
    public String getItemName() { return itemName; }
    public LocalDateTime getEndTime() { return endTime; }
    public AuctionStatus getStatus() { return status; }
}
