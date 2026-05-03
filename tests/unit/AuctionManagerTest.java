import manager.AuctionManager;
import model.auction.Auction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test AuctionManager — không kết nối DB, test trực tiếp trên Auction object.
 */
class AuctionManagerTest {

    private Auction auction;

    @BeforeEach
    void setUp() {
        auction = new Auction(
                "item-test", "seller-1", 100.0,
                LocalDateTime.now().minusMinutes(5),
                LocalDateTime.now().plusHours(1)
        );
    }

    // ── Singleton ─────────────────────────────────────────────

    @Test
    void singletonInstance_shouldBeSame() {
        AuctionManager m1 = AuctionManager.getInstance();
        AuctionManager m2 = AuctionManager.getInstance();
        assertSame(m1, m2);
    }

    // ── State transitions ────────────────────────────────────

    @Test
    void newAuction_defaultStatus_shouldBeOpen() {
        assertEquals(AuctionStatus.OPEN, auction.getStatus());
    }

    @Test
    void setRunning_fromOpen_shouldSucceed() {
        auction.setStatus(AuctionStatus.RUNNING);
        assertEquals(AuctionStatus.RUNNING, auction.getStatus());
    }

    @Test
    void closeAuction_withWinner_shouldBePaid() {
        auction.setStatus(AuctionStatus.RUNNING);
        auction.updateBid(200.0, "bidder-1");

        // Simulate close logic (không cần DB)
        auction.setStatus(AuctionStatus.FINISHED);
        if (auction.getCurrentWinnerId() != null) {
            auction.setStatus(AuctionStatus.PAID);
        } else {
            auction.setStatus(AuctionStatus.CANCELED);
        }

        assertEquals(AuctionStatus.PAID, auction.getStatus());
        assertEquals("bidder-1", auction.getCurrentWinnerId());
    }

    @Test
    void closeAuction_withoutBid_shouldBeCanceled() {
        auction.setStatus(AuctionStatus.RUNNING);
        // Không có bid → currentWinnerId = null

        auction.setStatus(AuctionStatus.FINISHED);
        if (auction.getCurrentWinnerId() != null) {
            auction.setStatus(AuctionStatus.PAID);
        } else {
            auction.setStatus(AuctionStatus.CANCELED);
        }

        assertEquals(AuctionStatus.CANCELED, auction.getStatus());
    }

    // ── Extend (Anti-Sniping) ────────────────────────────────

    @Test
    void extendEndTime_shouldIncreaseEndTime() {
        auction.setStatus(AuctionStatus.RUNNING);
        LocalDateTime originalEnd = auction.getEndTime();
        auction.extendEndTime(60);
        assertTrue(auction.getEndTime().isAfter(originalEnd));
        assertEquals(originalEnd.plusSeconds(60), auction.getEndTime());
    }

    @Test
    void extendEndTime_multipleTimes_shouldAccumulate() {
        auction.setStatus(AuctionStatus.RUNNING);
        LocalDateTime originalEnd = auction.getEndTime();
        auction.extendEndTime(30);
        auction.extendEndTime(30);
        assertEquals(originalEnd.plusSeconds(60), auction.getEndTime());
    }

    // ── Winner ───────────────────────────────────────────────

    @Test
    void updateBid_shouldChangeWinnerAndPrice() {
        auction.setStatus(AuctionStatus.RUNNING);
        auction.updateBid(150.0, "bidder-A");
        assertEquals(150.0, auction.getCurrentPrice());
        assertEquals("bidder-A", auction.getCurrentWinnerId());

        auction.updateBid(200.0, "bidder-B");
        assertEquals(200.0, auction.getCurrentPrice());
        assertEquals("bidder-B", auction.getCurrentWinnerId());
    }
}