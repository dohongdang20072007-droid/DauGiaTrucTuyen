import exception.AuctionClosedException;
import exception.InvalidBidException;
import model.auction.Auction;
import model.bid.BidTransaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import strategy.NormalBidStrategy;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class BiddingServiceTest {

    private Auction auction;
    private NormalBidStrategy strategy;

    @BeforeEach
    void setUp() {
        auction  = new Auction("item-1", "seller-1", 100.0,
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusHours(1));
        auction.setStatus(AuctionStatus.RUNNING);
        strategy = new NormalBidStrategy();
    }

    @Test
    void bidHigherThanCurrent_shouldSucceed() {
        BidTransaction tx = strategy.execute(auction, "bidder-1", 150.0);
        assertEquals(150.0, tx.getAmount());
        assertEquals("bidder-1", auction.getCurrentWinnerId());
    }

    @Test
    void bidEqualToCurrent_shouldThrowInvalidBid() {
        assertThrows(InvalidBidException.class,
                () -> strategy.execute(auction, "bidder-1", 100.0));
    }

    @Test
    void bidLowerThanCurrent_shouldThrowInvalidBid() {
        assertThrows(InvalidBidException.class,
                () -> strategy.execute(auction, "bidder-1", 50.0));
    }

    @Test
    void bidOnClosedAuction_shouldThrowAuctionClosed() {
        auction.setStatus(AuctionStatus.FINISHED);
        assertThrows(AuctionClosedException.class,
                () -> strategy.execute(auction, "bidder-1", 200.0));
    }

    @Test
    void bidOnExpiredAuction_shouldThrowAuctionClosed() {
        Auction expired = new Auction("item-2", "seller-1", 100.0,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusHours(1));
        expired.setStatus(AuctionStatus.RUNNING);
        assertThrows(AuctionClosedException.class,
                () -> strategy.execute(expired, "bidder-1", 200.0));
    }
}

