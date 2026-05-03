package strategy;

import exception.AuctionClosedException;
import exception.InvalidBidException;
import model.auction.Auction;
import model.bid.BidTransaction;
import shared.enums.AuctionStatus;

import java.time.LocalDateTime;

/**
 * Chiến lược đặt giá thông thường.
 */
public class NormalBidStrategy implements BidStrategy {

    @Override
    public BidTransaction execute(Auction auction, String bidderId, double amount) {
        // Kiểm tra phiên đang hoạt động
        if (auction.getStatus() != AuctionStatus.RUNNING) {
            throw new AuctionClosedException("Phiên đấu giá không ở trạng thái RUNNING: " + auction.getId());
        }
        // Kiểm tra thời gian
        if (LocalDateTime.now().isAfter(auction.getEndTime())) {
            throw new AuctionClosedException("Phiên đấu giá đã hết thời gian: " + auction.getId());
        }
        // Kiểm tra giá hợp lệ
        if (amount <= auction.getCurrentPrice()) {
            throw new InvalidBidException(
                    String.format("Giá đặt %.2f phải cao hơn giá hiện tại %.2f",
                            amount, auction.getCurrentPrice()));
        }
        auction.updateBid(amount, bidderId);
        return new BidTransaction(auction.getId(), bidderId, amount);
    }
}
