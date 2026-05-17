package realtime;

import shared.dto.BidDTO;

/**
 * Observer interface – nhận thông báo khi có bid mới.
 */
public interface AuctionObserver {
    void onBidUpdate(String auctionId, BidDTO bidDTO);
}
