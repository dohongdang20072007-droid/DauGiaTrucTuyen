package repository;

import config.DatabaseConfig;
import model.bid.BidTransaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lưu và truy vấn lịch sử bid.
 */
public class BidRepository {

    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }

    public void save(BidTransaction bid) throws SQLException {
        String sql = "INSERT INTO bids(id, auction_id, bidder_id, amount, bid_time) VALUES(?,?,?,?,?)";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bid.getId());
            ps.setString(2, bid.getAuctionId());
            ps.setString(3, bid.getBidderId());
            ps.setDouble(4, bid.getAmount());
            ps.setTimestamp(5, Timestamp.valueOf(bid.getBidTime()));
            ps.executeUpdate();
        }
    }

    public List<BidTransaction> findByAuctionId(String auctionId) throws SQLException {
        List<BidTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM bids WHERE auction_id = ? ORDER BY bid_time ASC";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, auctionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new BidTransaction(
                            rs.getString("id"),
                            rs.getString("auction_id"),
                            rs.getString("bidder_id"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("bid_time").toLocalDateTime()
                    ));
                }
            }
        }
        return list;
    }

    public List<BidTransaction> findByBidderId(String bidderId) throws SQLException {
        List<BidTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM bids WHERE bidder_id = ? ORDER BY bid_time DESC";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, bidderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new BidTransaction(
                            rs.getString("id"),
                            rs.getString("auction_id"),
                            rs.getString("bidder_id"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("bid_time").toLocalDateTime()
                    ));
                }
            }
        }
        return list;
    }
}
