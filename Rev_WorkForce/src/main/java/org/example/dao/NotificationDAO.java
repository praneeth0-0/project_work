package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.example.util.DBConnection;

public class NotificationDAO {

    public void addNotification(int empId, String message) {

        String sql = """
                    INSERT INTO notifications (emp_id, message)
                    VALUES (?, ?)
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setInt(1, empId);
            ps.setString(2, message);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewNotifications(int empId) {

        String sql = """
                    SELECT notification_id, message, is_read, created_at
                    FROM notifications
                    WHERE emp_id = ?
                    ORDER BY created_at DESC
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n----- NOTIFICATIONS -----");

            boolean found = false;

            while (rs.next()) {
                found = true;
                String status = rs.getBoolean("is_read") ? "READ" : "UNREAD";

                System.out.println(
                        "[" + status + "] " +
                                rs.getTimestamp("created_at") + " - " +
                                rs.getString("message"));
            }

            if (!found) {
                System.out.println("No notifications");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
