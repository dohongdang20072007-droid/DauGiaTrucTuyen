package repository;

import config.DatabaseConfig;
import factory.ItemFactory;
import model.item.Item;
import shared.enums.ItemType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CRUD item – lưu trữ vào bảng items + bảng phụ theo loại.
 */
public class ItemRepository {

    private Connection conn() throws SQLException {
        return DatabaseConfig.getInstance().getConnection();
    }

    public void save(Item item) throws SQLException {
        String sql = "INSERT INTO items(id, name, description, starting_price, seller_id, item_type) VALUES(?,?,?,?,?,?)";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, item.getName());
            ps.setString(3, item.getDescription());
            ps.setDouble(4, item.getStartingPrice());
            ps.setString(5, item.getSellerId());
            ps.setString(6, item.getItemType().name());
            ps.executeUpdate();
        }
    }

    public Optional<Item> findById(String id) throws SQLException {
        String sql = "SELECT * FROM items WHERE id = ?";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        }
        return Optional.empty();
    }

    public List<Item> findBySellerId(String sellerId) throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT * FROM items WHERE seller_id = ?";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Item> findAll() throws SQLException {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT * FROM items";
        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void update(Item item) throws SQLException {
        String sql = "UPDATE items SET name=?, description=?, starting_price=? WHERE id=?";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getDescription());
            ps.setDouble(3, item.getStartingPrice());
            ps.setString(4, item.getId());
            ps.executeUpdate();
        }
    }

    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection c = conn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.executeUpdate();
        }
    }

    private Item mapRow(ResultSet rs) throws SQLException {
        String   id           = rs.getString("id");
        String   name         = rs.getString("name");
        String   description  = rs.getString("description");
        double   startPrice   = rs.getDouble("starting_price");
        String   sellerId     = rs.getString("seller_id");
        ItemType itemType     = ItemType.valueOf(rs.getString("item_type"));
        return ItemFactory.create(id, name, description, startPrice, sellerId, itemType, null);
    }
}
