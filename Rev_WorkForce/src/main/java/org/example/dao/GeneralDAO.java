package org.example.dao;

import org.example.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class GeneralDAO {

    public void postAnnouncement(int empId, String title, String message) {
        String sql = "INSERT INTO announcements (title, message, posted_by) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, message);
            ps.setInt(3, empId);
            ps.executeUpdate();
            System.out.println(" Announcement posted successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewAnnouncements() {
        String sql = """
                    SELECT a.title, a.message, e.emp_name, a.created_at
                    FROM announcements a
                    JOIN employees e ON a.posted_by = e.emp_id
                    ORDER BY a.created_at DESC LIMIT 10
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---- COMPANY ANNOUNCEMENTS ----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        " " + rs.getString("title") + " (" + rs.getTimestamp("created_at") + ")\n" +
                                "By: " + rs.getString("emp_name") + "\n" +
                                "Message: " + rs.getString("message") + "\n" +
                                "-----------------------------");
            }
            if (!found)
                System.out.println("No announcements.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewUpcomingBirthdays() {
        String sql = """
                    SELECT emp_name, dob
                    FROM employees
                    WHERE DATE_FORMAT(dob, '%m-%d') BETWEEN DATE_FORMAT(NOW(), '%m-%d')
                    AND DATE_FORMAT(DATE_ADD(NOW(), INTERVAL 7 DAY), '%m-%d')
                    ORDER BY DATE_FORMAT(dob, '%m-%d')
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n Upcoming Birthdays (Next 7 days) ");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(" - " + rs.getString("emp_name") + " (" + rs.getDate("dob") + ")");
            }
            if (!found)
                System.out.println("No upcoming birthdays.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewWorkAnniversaries() {
        String sql = """
                    SELECT emp_name, joining_date
                    FROM employees
                    WHERE MONTH(joining_date) = MONTH(NOW())
                    AND is_active = TRUE
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n Work Anniversaries (This Month) ");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(" - " + rs.getString("emp_name") + " Joined: " + rs.getDate("joining_date"));
            }
            if (!found)
                System.out.println("No anniversaries this month.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
