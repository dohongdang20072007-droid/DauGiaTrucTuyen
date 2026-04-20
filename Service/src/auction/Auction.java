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

    public synchronized boolean placeBid(Bidder bidder, double bidAmount) {//Hàm đặt giá, cần synchronized để giải quyết các khách hàng đấu giá cùng thời điểm
        if (!isOpen()) {
            System.out.println("Loi: Phien dau gia da dong hoac chua bat dau.");
            return false;
        }
        if (bidAmount > this.currentPrice) {
            this.currentPrice = bidAmount;
            this.highestBidder = bidder;
            System.out.println("Dat gia thanh cong! Gia moi: " + currentPrice);
            return true;
        }
        else{
            System.out.println("Loi: Gia phai dat cao hon gia hien tai.");
            return false;
        }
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
