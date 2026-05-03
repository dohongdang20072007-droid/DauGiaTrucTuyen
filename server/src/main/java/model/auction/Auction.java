package model.auction;

import model.base.Entity;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;

/**
 * Entity phiên đấu giá.
 */
public class Auction extends Entity {

    private final String itemId;
    private final String sellerId;
    private double currentPrice;
    private String currentWinnerId; // null nếu chưa có bid
    private final LocalDateTime startTime;
    private LocalDateTime endTime;
    private AuctionStatus status;

    public Auction(String itemId, String sellerId, double startingPrice,
                   LocalDateTime startTime, LocalDateTime endTime) {
        super();
        this.itemId          = itemId;
        this.sellerId        = sellerId;
        this.currentPrice    = startingPrice;
        this.currentWinnerId = null;
        this.startTime       = startTime;
        this.endTime         = endTime;
        this.status          = AuctionStatus.OPEN;
    }

    public Auction(String id, String itemId, String sellerId, double currentPrice,
                   String currentWinnerId, LocalDateTime startTime,
                   LocalDateTime endTime, AuctionStatus status) {
        super(id);
        this.itemId          = itemId;
        this.sellerId        = sellerId;
        this.currentPrice    = currentPrice;
        this.currentWinnerId = currentWinnerId;
        this.startTime       = startTime;
        this.endTime         = endTime;
        this.status          = status;
    }

    // ── Getters ────────────────────────────────────────────────
    public String        getItemId()          { return itemId; }
    public String        getSellerId()        { return sellerId; }
    public double        getCurrentPrice()    { return currentPrice; }
    public String        getCurrentWinnerId() { return currentWinnerId; }
    public LocalDateTime getStartTime()       { return startTime; }
    public LocalDateTime getEndTime()         { return endTime; }
    public AuctionStatus getStatus()          { return status; }

    // ── Setters (nghiệp vụ) ───────────────────────────────────
    public synchronized void updateBid(double newPrice, String bidderId) {
        this.currentPrice    = newPrice;
        this.currentWinnerId = bidderId;
        touch();
    }

    public synchronized void extendEndTime(long extraSeconds) {
        this.endTime = endTime.plusSeconds(extraSeconds);
        touch();
    }

    public void setStatus(AuctionStatus status) {
        this.status = status;
        touch();
    }

    @Override
    public String printInfo() {
        return String.format("Auction[%s] item=%s status=%s price=%.2f winner=%s end=%s",
                getId(), itemId, status, currentPrice, currentWinnerId, endTime);
    }
}
