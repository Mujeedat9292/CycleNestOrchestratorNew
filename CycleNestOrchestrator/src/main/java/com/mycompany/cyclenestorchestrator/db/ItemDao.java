/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cyclenestorchestrator.db;

/**
 *
 * @author adeye
 */
import com.mycompany.cyclenestorchestrator.model.Item;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDao {

    public static void insert(Item i) throws Exception {

        String sql =
                "INSERT OR REPLACE INTO items " +
                "(itemId, ownerId, name, category, location, dailyRate, availability, condition, description, latitude, longitude) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, i.getItemId());
            ps.setString(2, i.getOwnerId());
            ps.setString(3, i.getName());
            ps.setString(4, i.getCategory());
            ps.setString(5, i.getLocation());
            ps.setDouble(6, i.getDailyRate());
            ps.setInt(7, i.isAvailability() ? 1 : 0);
            ps.setString(8, i.getCondition());
            ps.setString(9, i.getDescription());

            // latitude (nullable)
            if (i.getLatitude() != null) {
                ps.setDouble(10, i.getLatitude());
            } else {
                ps.setNull(10, Types.REAL);
            }

            // longitude (nullable)
            if (i.getLongitude() != null) {
                ps.setDouble(11, i.getLongitude());
            } else {
                ps.setNull(11, Types.REAL);
            }

            ps.executeUpdate();
        }
    }

    public static List<Item> findAll() throws Exception {
        List<Item> list = new ArrayList<>();
        String sql = "SELECT * FROM items";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Item i = mapRowToItem(rs);
                list.add(i);
            }
        }
        return list;
    }

    public static int count() throws Exception {
        String sql = "SELECT COUNT(*) FROM items";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public static Item findById(String id) throws Exception {
        String sql = "SELECT * FROM items WHERE itemId=?";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return mapRowToItem(rs);
            }
        }
    }

    // Helper: map DB row -> Item (includes latitude/longitude safely)
    private static Item mapRowToItem(ResultSet rs) throws SQLException {
        Item i = new Item();
        i.setItemId(rs.getString("itemId"));
        i.setOwnerId(rs.getString("ownerId"));
        i.setName(rs.getString("name"));
        i.setCategory(rs.getString("category"));
        i.setLocation(rs.getString("location"));
        i.setDailyRate(rs.getDouble("dailyRate"));
        i.setAvailability(rs.getInt("availability") == 1);
        i.setCondition(rs.getString("condition"));
        i.setDescription(rs.getString("description"));

        // latitude (nullable)
        double lat = rs.getDouble("latitude");
        if (!rs.wasNull()) i.setLatitude(lat);

        // longitude (nullable)
        double lon = rs.getDouble("longitude");
        if (!rs.wasNull()) i.setLongitude(lon);

        return i;
    }
}