package repository;

import config.DatabaseConfig;
import model.auction.Auction;
import enums.AuctionStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CRUD phiên đấu giá.
 */
public class AuctionRepository {

    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }

    public void save(Auction auction) throws SQLException {
        String sql = """
                INSERT INTO auctions(
                    id, item_id, seller_id, current_price, current_winner_id,
                    start_time, end_time, status
                )
                VALUES(?,?,?,?,?,?,?,?)
                """;

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, auction.getId());
            ps.setString(2, auction.getItemId());
            ps.setString(3, auction.getSellerId());
            ps.setDouble(4, auction.getCurrentPrice());
            ps.setString(5, auction.getCurrentWinnerId());
            ps.setTimestamp(6, Timestamp.valueOf(auction.getStartTime()));
            ps.setTimestamp(7, Timestamp.valueOf(auction.getEndTime()));
            ps.setString(8, auction.getStatus().name());
            ps.executeUpdate();
        }
    }

    public Optional<Auction> findById(String id) throws SQLException {
        String sql = "SELECT * FROM auctions WHERE id = ?";

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }

        return Optional.empty();
    }

    public List<Auction> findByStatus(AuctionStatus status) throws SQLException {
        List<Auction> list = new ArrayList<>();
        String sql = "SELECT * FROM auctions WHERE status = ? ORDER BY start_time DESC";

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }

    public List<Auction> findExpiredOpenOrRunningAuctions(LocalDateTime now) throws SQLException {
        List<Auction> list = new ArrayList<>();
        String sql = """
                SELECT * FROM auctions
                WHERE status IN (?, ?)
                  AND end_time <= ?
                ORDER BY start_time DESC
                """;

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, AuctionStatus.OPEN.name());
            ps.setString(2, AuctionStatus.RUNNING.name());
            ps.setTimestamp(3, Timestamp.valueOf(now));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }

    public List<Auction> findBySellerId(String sellerId) throws SQLException {
        List<Auction> list = new ArrayList<>();
        String sql = "SELECT * FROM auctions WHERE seller_id = ? ORDER BY start_time DESC";

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, sellerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }

        return list;
    }

    public List<Auction> findAll() throws SQLException {
        List<Auction> list = new ArrayList<>();
        String sql = "SELECT * FROM auctions ORDER BY start_time DESC";

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }

        return list;
    }

    public void updateBidState(String auctionId, double newPrice, String winnerId) throws SQLException {
        String sql = """
                UPDATE auctions
                SET current_price = ?, current_winner_id = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setDouble(1, newPrice);
            ps.setString(2, winnerId);
            ps.setString(3, auctionId);
            ps.executeUpdate();
        }
    }

    public void updateStatus(String auctionId, AuctionStatus status) throws SQLException {
        String sql = """
                UPDATE auctions
                SET status = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, auctionId);
            ps.executeUpdate();
        }
    }

    public void updateEndTime(String auctionId, LocalDateTime newEndTime) throws SQLException {
        String sql = """
                UPDATE auctions
                SET end_time = ?, updated_at = CURRENT_TIMESTAMP
                WHERE id = ?
                """;

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(newEndTime));
            ps.setString(2, auctionId);
            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM auctions WHERE id = ?";

        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    private Auction mapRow(ResultSet rs) throws SQLException {
        return new Auction(
                rs.getString("id"),
                rs.getString("item_id"),
                rs.getString("seller_id"),
                rs.getDouble("current_price"),
                rs.getString("current_winner_id"),
                rs.getTimestamp("start_time").toLocalDateTime(),
                rs.getTimestamp("end_time").toLocalDateTime(),
                AuctionStatus.valueOf(rs.getString("status"))
        );
    }
}
