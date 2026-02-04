package org.example.dao;

import org.example.util.DBConnection;
import java.sql.*;

public class LeaveDAO {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public void applyLeave(int empId, int leaveTypeId, String startDate, String endDate, String reason) {
        String sql = """
                    INSERT INTO leave_requests
                    (emp_id, leave_type_id, start_date, end_date, reason)
                    VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBConnection.getConnection()) {
            int requestedDays = calculateLeaveDays(java.sql.Date.valueOf(startDate), java.sql.Date.valueOf(endDate));
            int availableDays = getAvailableLeaveDays(empId, leaveTypeId);

            if (requestedDays > availableDays) {
                System.out.println(" Not enough leave balance");
                return;
            }

            employeeDAO.showManagerDetails(empId);

            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, empId);
                ps.setInt(2, leaveTypeId);
                ps.setString(3, startDate);
                ps.setString(4, endDate);
                ps.setString(5, reason);
                ps.executeUpdate();

                int leaveId = -1;
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    leaveId = rs.getInt(1);
                }

                notificationDAO.addNotification(empId,
                        "Leave ID " + leaveId + " applied from " + startDate + " to " + endDate);

                Integer managerId = employeeDAO.getManagerId(empId);
                if (managerId != null && managerId != 0) {
                    notificationDAO.addNotification(managerId, "New leave request (Leave ID " + leaveId
                            + ") submitted by employee ID " + empId + " from " + startDate + " to " + endDate);
                }
                System.out.println(" Leave applied successfully");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cancelLeave(int empId, int leaveId) {
        String sql = """
                    DELETE FROM leave_requests
                    WHERE leave_id = ? AND emp_id = ? AND status = 'PENDING'
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leaveId);
            ps.setInt(2, empId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println(" Leave request cancelled successfully");
            } else {
                System.out.println(" Cannot cancel leave (already processed or invalid)");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewLeaveStatus(int empId) {
        String sql = """
                    SELECT lt.leave_name, lr.start_date, lr.end_date, lr.reason, lr.status
                    FROM leave_requests lr
                    JOIN leave_types lt ON lr.leave_type_id = lt.leave_type_id
                    WHERE lr.emp_id = ?
                    ORDER BY lr.applied_at DESC
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n----- YOUR LEAVE REQUESTS -----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getString("leave_name") + " | " +
                                rs.getDate("start_date") + " → " +
                                rs.getDate("end_date") + " | " +
                                rs.getString("status") + " | " +
                                rs.getString("reason"));
            }
            if (!found)
                System.out.println("No leave requests found");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewLeaveBalance(int empId) {
        String sql = """
                    SELECT lt.leave_name, lb.available_days
                    FROM leave_balance lb
                    JOIN leave_types lt ON lb.leave_type_id = lt.leave_type_id
                    WHERE lb.emp_id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n----- LEAVE BALANCE -----");
            while (rs.next()) {
                System.out.println(rs.getString("leave_name") + ": " + rs.getInt("available_days") + " days");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewPendingLeavesForManager(int managerId) {
        String sql = """
                    SELECT lr.leave_id, e.emp_name, lt.leave_name, lr.start_date, lr.end_date, lr.reason
                    FROM leave_requests lr
                    JOIN employees e ON lr.emp_id = e.emp_id
                    JOIN leave_types lt ON lr.leave_type_id = lt.leave_type_id
                    WHERE e.manager_id = ? AND lr.status = 'PENDING'
                    ORDER BY lr.applied_at
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            ResultSet rs = ps.executeQuery();
            System.out.println("\n----- PENDING LEAVE REQUESTS -----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        "Leave ID: " + rs.getInt("leave_id") + " | " +
                                "Employee: " + rs.getString("emp_name") + " | " +
                                rs.getString("leave_name") + " | " +
                                rs.getDate("start_date") + " → " +
                                rs.getDate("end_date") + " | " +
                                rs.getString("reason"));
            }
            if (!found)
                System.out.println("No pending leave requests");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateLeaveStatus(int leaveId, int managerId, String decision) {
        String updateLeaveSql = "UPDATE leave_requests SET status = ?, approved_by = ? WHERE leave_id = ? AND status = 'PENDING'";
        String updateBalanceSql = "UPDATE leave_balance SET available_days = available_days - ? WHERE emp_id = ? AND leave_type_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement ps1 = conn.prepareStatement(updateLeaveSql);
            ps1.setString(1, decision);
            ps1.setInt(2, managerId);
            ps1.setInt(3, leaveId);

            int rows = ps1.executeUpdate();
            if (rows == 0) {
                System.out.println(" Invalid leave ID or already processed");
                conn.rollback();
                return;
            }

            if (decision.equals("REJECTED")) {
                Integer empId = getEmployeeIdByLeaveId(leaveId);
                if (empId != null) {
                    notificationDAO.addNotification(empId,
                            "Your leave request (Leave ID " + leaveId + ") has been REJECTED");
                }
                conn.commit();
                System.out.println(" Leave rejected successfully");
                return;
            }

            ResultSet rs = getLeaveDetails(conn, leaveId);
            if (!rs.next()) {
                conn.rollback();
                return;
            }

            int empId = rs.getInt("emp_id");
            int leaveTypeId = rs.getInt("leave_type_id");
            java.sql.Date start = rs.getDate("start_date");
            java.sql.Date end = rs.getDate("end_date");
            int days = calculateLeaveDays(start, end);

            PreparedStatement ps2 = conn.prepareStatement(updateBalanceSql);
            ps2.setInt(1, days);
            ps2.setInt(2, empId);
            ps2.setInt(3, leaveTypeId);
            ps2.executeUpdate();

            conn.commit();
            notificationDAO.addNotification(empId, "Your leave request (Leave ID " + leaveId + ") has been APPROVED");
            System.out.println(" Leave approved and balance updated");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewTeamLeaveBalance(int managerId) {
        String sql = """
                    SELECT e.emp_name, lt.leave_name, lb.available_days
                    FROM employees e
                    JOIN leave_balance lb ON e.emp_id = lb.emp_id
                    JOIN leave_types lt ON lb.leave_type_id = lt.leave_type_id
                    WHERE e.manager_id = ?
                    ORDER BY e.emp_name
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n---- TEAM LEAVE BALANCE ----");
            while (rs.next()) {
                System.out.println(rs.getString("emp_name") + " | " + rs.getString("leave_name") + ": "
                        + rs.getInt("available_days"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int calculateLeaveDays(java.sql.Date start, java.sql.Date end) {
        long diff = end.getTime() - start.getTime();
        return (int) (diff / (1000 * 60 * 60 * 24)) + 1;
    }

    private ResultSet getLeaveDetails(Connection conn, int leaveId) throws Exception {
        String sql = "SELECT emp_id, leave_type_id, start_date, end_date FROM leave_requests WHERE leave_id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, leaveId);
        return ps.executeQuery();
    }

    public int getAvailableLeaveDays(int empId, int leaveTypeId) {
        String sql = "SELECT available_days FROM leave_balance WHERE emp_id = ? AND leave_type_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, leaveTypeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("available_days");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    public void updateLeaveBalance(int empId, int leaveTypeId, int newBalance) {
        String sql = "UPDATE leave_balance SET available_days = ? WHERE emp_id = ? AND leave_type_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newBalance);
            ps.setInt(2, empId);
            ps.setInt(3, leaveTypeId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println(" Leave balance updated successfully");
            } else {
                System.out.println(" Failed to update balance (Check Employee ID or Leave Type ID)");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void adminRevokeLeave(int leaveId) {
        String checkSql = "SELECT * FROM leave_requests WHERE leave_id = ?";
        String updateStatusSql = "UPDATE leave_requests SET status = 'REVOKED' WHERE leave_id = ?";
        String refundSql = "UPDATE leave_balance SET available_days = available_days + ? WHERE emp_id = ? AND leave_type_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int empId = 0, leaveTypeId = 0, days = 0;
            String status = "";

            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, leaveId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    empId = rs.getInt("emp_id");
                    leaveTypeId = rs.getInt("leave_type_id");
                    status = rs.getString("status");
                    days = calculateLeaveDays(rs.getDate("start_date"), rs.getDate("end_date"));
                } else {
                    System.out.println(" Leave ID not found.");
                    conn.rollback();
                    return;
                }
            }

            if (!status.equals("APPROVED")) {
                if (status.equals("PENDING")) {

                    String cancelSql = "UPDATE leave_requests SET status = 'CANCELLED' WHERE leave_id = ?";
                    try (PreparedStatement ps = conn.prepareStatement(cancelSql)) {
                        ps.setInt(1, leaveId);
                        ps.executeUpdate();
                    }
                    System.out.println(" Pending leave cancelled.");
                    notificationDAO.addNotification(empId,
                            "Your leave request " + leaveId + " was cancelled by Admin.");
                    conn.commit();
                    return;
                }
                System.out.println(" Only APPROVED or PENDING leaves can be revoked/cancelled.");
                conn.rollback();
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement(updateStatusSql)) {
                ps.setInt(1, leaveId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(refundSql)) {
                ps.setInt(1, days);
                ps.setInt(2, empId);
                ps.setInt(3, leaveTypeId);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println(" Leave revoked and balance refunded.");
            notificationDAO.addNotification(empId, "Your approved leave " + leaveId + " was REVOKED by Admin.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void leaveReportByDepartment() {
        String sql = """
                    SELECT d.department_name, lt.leave_name, COUNT(lr.leave_id) as total_leaves
                    FROM leave_requests lr
                    JOIN employees e ON lr.emp_id = e.emp_id
                    JOIN departments d ON e.department_id = d.department_id
                    JOIN leave_types lt ON lr.leave_type_id = lt.leave_type_id
                    WHERE lr.status = 'APPROVED'
                    GROUP BY d.department_name, lt.leave_name
                    ORDER BY d.department_name
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---- LEAVE REPORT (By Department) ----");
            while (rs.next()) {
                System.out.println(rs.getString("department_name") + " | " +
                        rs.getString("leave_name") + ": " + rs.getInt("total_leaves") + " approved leaves");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void leaveReportByEmployee() {
        String sql = """
                    SELECT e.emp_name, lt.leave_name, COUNT(lr.leave_id) as total_leaves
                    FROM leave_requests lr
                    JOIN employees e ON lr.emp_id = e.emp_id
                    JOIN leave_types lt ON lr.leave_type_id = lt.leave_type_id
                    WHERE lr.status = 'APPROVED'
                    GROUP BY e.emp_name, lt.leave_name
                    ORDER BY e.emp_name
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---- LEAVE REPORT (By Employee) ----");
            while (rs.next()) {
                System.out.println(rs.getString("emp_name") + " | " +
                        rs.getString("leave_name") + ": " + rs.getInt("total_leaves") + " approved leaves");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Integer getEmployeeIdByLeaveId(int leaveId) {
        String sql = "SELECT emp_id FROM leave_requests WHERE leave_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, leaveId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("emp_id");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
