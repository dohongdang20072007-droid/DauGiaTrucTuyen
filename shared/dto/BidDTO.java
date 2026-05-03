package shared.dto;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class BidDTO {
    private String id;
    private String auctionId;

    private String bidderId;
    private String bidder;

    private double amount;

    private LocalDateTime bidTime;
    private String timestamp;
    private long timestampMillis;

    public BidDTO() {
    }

    public BidDTO(String id,
                  String auctionId,
                  String bidderId,
                  double amount,
                  LocalDateTime bidTime) {
        this.id = id;
        this.auctionId = auctionId;
        this.bidderId = bidderId;
        this.bidder = bidderId;
        this.amount = amount;
        setBidTime(bidTime);
    }

    public BidDTO(String id,
                  String auctionId,
                  String bidderId,
                  String bidder,
                  double amount,
                  LocalDateTime bidTime) {
        this.id = id;
        this.auctionId = auctionId;
        this.bidderId = bidderId;
        this.bidder = bidder;
        this.amount = amount;
        setBidTime(bidTime);
    }

    public String getId() {
        return id;
    }

    public String getAuctionId() {
        return auctionId;
    }

    public String getBidderId() {
        return bidderId;
    }

    public String getBidder() {
        return bidder;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public long getTimestampMillis() {
        return timestampMillis;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setAuctionId(String auctionId) {
        this.auctionId = auctionId;
    }

    public void setBidderId(String bidderId) {
        this.bidderId = bidderId;
        if (this.bidder == null) {
            this.bidder = bidderId;
        }
    }

    public void setBidder(String bidder) {
        this.bidder = bidder;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setBidTime(LocalDateTime bidTime) {
        this.bidTime = bidTime;

        if (bidTime != null) {
            this.timestamp = bidTime.toString();
            this.timestampMillis = bidTime
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
        }
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public void setTimestampMillis(long timestampMillis) {
        this.timestampMillis = timestampMillis;
    }
}
