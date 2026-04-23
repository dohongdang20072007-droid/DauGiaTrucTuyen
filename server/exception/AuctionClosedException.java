package exception;

import auction.AuctionStatus;

public class AuctionClosedException extends AuctionSystemException {

    private final String auctionId;
    private final AuctionStatus currentStatus;

    /** Constructor đầy đủ — truyền cả status để caller biết lý do */
    public AuctionClosedException(String message,
                                  String auctionId,
                                  AuctionStatus currentStatus) {
        super(message, "AUCTION_CLOSED");
        this.auctionId     = auctionId;
        this.currentStatus = currentStatus;
    }

    /** Constructor đơn giản khi không cần truyền status */
    public AuctionClosedException(String message, String auctionId) {
        super(message, "AUCTION_CLOSED");
        this.auctionId     = auctionId;
        this.currentStatus = null;
    }

    public String        getAuctionId()     { return auctionId; }
    public AuctionStatus getCurrentStatus() { return currentStatus; } // có thể null
}
