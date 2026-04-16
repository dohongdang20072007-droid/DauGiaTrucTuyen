package auction;

import java.time.LocalDateTime;

public class Auction {
    private String auctionId;
    private Item itemName;         // Tên sản phẩm
    private double currentPrice;   // Giá hiện tại
    private Bidder highestBidder;  // Người đang trả giá cao nhất
    private LocalDateTime endTime; // Thời gian kết thúc
    private AuctionStatus status; 

    public Auction(String auctionId, String itemName, double startPrice, LocalDateTime endTime) {
        this.auctionId = auctionId;
        this.itemName = itemName;
        this.currentPrice = startPrice;
        this.endTime = endTime;
        this.status = AuctionStatus.OPEN;
    }
    public String getAuctionId() { return auctionId; }
    public Item itemName() {
    public double getCurrentPrice() { return currentPrice; }
    public LocalDateTime getEndTime() { return endTime; }
    public AuctionStatus getStatus() { return status; }
    
}
