package com.mycompany.cyclenestorchestrator.db;

import com.mycompany.cyclenestorchestrator.model.RentalRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for rental requests.
 * Uses the RentalRequest model POJO (with Jackson annotations) rather than
 * an inner class, so the same object travels cleanly from DB -> REST layer
 * and is serialized by Jackson consistently.
 *
 * @author adeye
 */
public class RequestDao {

    public static void insert(RentalRequest r) throws Exception {
        String sql = "INSERT INTO requests(requestId,itemId,renterId,daysRequested,status) VALUES(?,?,?,?,?)";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, r.getRequestId());
            ps.setString(2, r.getItemId());
            ps.setString(3, r.getRenterId());
            ps.setInt(4, r.getDaysRequested());
            ps.setString(5, r.getStatus());
            ps.executeUpdate();
        }
    }

    public static List<RentalRequest> findAll() throws Exception {
        String sql = "SELECT requestId,itemId,renterId,daysRequested,status FROM requests";
        List<RentalRequest> list = new ArrayList<>();

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static RentalRequest findById(String id) throws Exception {
        String sql = "SELECT requestId,itemId,renterId,daysRequested,status FROM requests WHERE requestId=?";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public static boolean updateStatus(String id, String newStatus) throws Exception {
        String sql = "UPDATE requests SET status=? WHERE requestId=?";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setString(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    public static boolean deleteById(String id) throws Exception {
        String sql = "DELETE FROM requests WHERE requestId=?";

        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    /** Maps a ResultSet row to a RentalRequest POJO. */
    private static RentalRequest mapRow(ResultSet rs) throws SQLException {
        RentalRequest r = new RentalRequest();
        r.setRequestId(rs.getString("requestId"));
        r.setItemId(rs.getString("itemId"));
        r.setRenterId(rs.getString("renterId"));
        r.setDaysRequested(rs.getInt("daysRequested"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}
