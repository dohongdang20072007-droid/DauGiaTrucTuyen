package auction;

import java.time.LocalDateTime;

public class Auction {//Lớp phiên đấu giá
    private String auctionId;
    private Item item;             // Sản phẩm được đấu giá
    private Seller seller;         // Người bán (Chủ phiên)
    private double currentPrice;   // Giá hiện tại
    private Bidder highestBidder;  // Người đang trả giá cao nhất
    private LocalDateTime endTime; // Thời gian kết thúc
    private String status;         // "OPEN", "CLOSED", "CANCELED"

    public Auction(String auctionId, Item item, Seller seller, double startPrice, LocalDateTime endTime) {
        this.auctionId = auctionId;
        this.item = item;
        this.seller = seller;
        this.currentPrice = startPrice;
        this.endTime = endTime;
        this.status = "OPEN";
    }
    public String getAuctionId() { return auctionId; }
    public double getCurrentPrice() { return currentPrice; }
    public LocalDateTime getEndTime() { return endTime; }
    public String getStatus() { return status; }



    // Phương thức để Admin gọi khi cần hủy
    public void setStatus(String status) {
        this.status = status;
    }
}