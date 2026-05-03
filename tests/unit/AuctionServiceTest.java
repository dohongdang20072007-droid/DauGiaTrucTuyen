import model.auction.Auction;
import org.junit.jupiter.api.Test;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AuctionServiceTest {

    @Test
    void auctionDefaultStatus_shouldBeOpen() {
        Auction auction = new Auction("item-1", "seller-1", 500.0,
                LocalDateTime.now().plusHours(1),
                LocalDateTime.now().plusHours(3));
        assertEquals(AuctionStatus.OPEN, auction.getStatus());
    }

    @Test
    void auctionTransition_openToRunning() {
        Auction auction = new Auction("item-1", "seller-1", 500.0,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2));
        auction.setStatus(AuctionStatus.RUNNING);
        assertEquals(AuctionStatus.RUNNING, auction.getStatus());
    }

    @Test
    void auctionTransition_runningToFinished() {
        Auction auction = new Auction("item-1", "seller-1", 500.0,
                LocalDateTime.now().minusHours(1),
                LocalDateTime.now().plusMinutes(1));
        auction.setStatus(AuctionStatus.RUNNING);
        auction.updateBid(750.0, "bidder-1");
        auction.setStatus(AuctionStatus.FINISHED);
        assertEquals(AuctionStatus.FINISHED, auction.getStatus());
        assertEquals("bidder-1", auction.getCurrentWinnerId());
        assertEquals(750.0, auction.getCurrentPrice());
    }
}
