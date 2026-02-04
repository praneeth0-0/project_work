package org.example.dao;

import org.example.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuditDAO {

    public void logAction(Integer empId, String type, String details) {
        String sql = "INSERT INTO audit_logs (action_by_emp_id, action_type, details) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, empId);
            ps.setString(2, type);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewAuditLogs() {
        String sql = """
                    SELECT a.log_id, e.emp_name, a.action_type, a.details, a.created_at
                    FROM audit_logs a
                    LEFT JOIN employees e ON a.action_by_emp_id = e.emp_id
                    ORDER BY a.created_at DESC LIMIT 50
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---- SYSTEM AUDIT LOGS (Last 50) ----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                String actor = (rs.getString("emp_name") != null) ? rs.getString("emp_name") : "SYSTEM";
                System.out.println(
                        "[" + rs.getTimestamp("created_at") + "] " +
                                actor + " performed " + rs.getString("action_type") +
                                ": " + rs.getString("details"));
            }
            if (!found) {
                System.out.println("No recent audits found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
