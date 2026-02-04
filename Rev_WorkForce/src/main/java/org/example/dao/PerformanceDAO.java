package org.example.dao;

import org.example.util.DBConnection;
import java.sql.*;

public class PerformanceDAO {

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final EmployeeDAO employeeDAO = new EmployeeDAO();

    public void addGoal(int empId, String description, String deadline, String priority) {
        String sql = """
                    INSERT INTO goals (emp_id, description, deadline, priority)
                    VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setString(2, description);
            ps.setDate(3, java.sql.Date.valueOf(deadline));
            ps.setString(4, priority);
            ps.executeUpdate();
            System.out.println(" Goal set successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewMyGoals(int empId) {
        String sql = "SELECT * FROM goals WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n---- MY GOALS ----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        "ID: " + rs.getInt("goal_id") + " | " +
                                rs.getString("description") + " | " +
                                "Deadline: " + rs.getDate("deadline") + " | " +
                                "Status: " + rs.getString("status") + " | " +
                                "Progress: " + rs.getInt("progress_percentage") + "%");
                if (rs.getString("manager_comment") != null) {
                    System.out.println("   Manager Comment: " + rs.getString("manager_comment"));
                }
            }
            if (!found) {
                System.out.println("No goals found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateGoalProgress(int goalId, int progress) {
        String sql = "UPDATE goals SET progress_percentage = ? WHERE goal_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, progress);
            ps.setInt(2, goalId);
            int rows = ps.executeUpdate();
            if (rows > 0)
                System.out.println(" Progress updated");
            else
                System.out.println(" Goal not found");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void submitHeightPerformanceReview(int empId, String achievements, String areas, int selfRating) {
        String sql = """
                    INSERT INTO performance_reviews (emp_id, achievements, areas_of_improvement, self_rating, status)
                    VALUES (?, ?, ?, ?, 'SUBMITTED')
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setString(2, achievements);
            ps.setString(3, areas);
            ps.setInt(4, selfRating);
            ps.executeUpdate();

            System.out.println(" Performance review submitted successfully");

            Integer managerId = employeeDAO.getManagerId(empId);
            if (managerId != null && managerId != 0) {
                notificationDAO.addNotification(managerId, "Employee " + empId + " submitted performance review.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewMyReviews(int empId) {
        String sql = "SELECT * FROM performance_reviews WHERE emp_id = ?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n---- MY REVIEWS ----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        "Review ID: " + rs.getInt("review_id") + "\n" +
                                "Status: " + rs.getString("status") + "\n" +
                                "Self Rating: " + rs.getInt("self_rating") + "/5\n" +
                                "Manager Rating: "
                                + (rs.getObject("manager_rating") != null ? rs.getInt("manager_rating") : "N/A") + "\n"
                                +
                                "Manager Feedback: " + rs.getString("manager_feedback") + "\n" +
                                "-----------------------------");
            }
            if (!found) {
                System.out.println("No reviews found.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewTeamReviews(int managerId) {
        String sql = """
                    SELECT r.review_id, e.emp_name, r.status, r.created_at
                    FROM performance_reviews r
                    JOIN employees e ON r.emp_id = e.emp_id
                    WHERE e.manager_id = ? AND r.status = 'SUBMITTED'
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, managerId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n---- PENDING REVIEWS FROM TEAM ----");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.println(
                        "Review ID: " + rs.getInt("review_id") + " | " +
                                "Employee: " + rs.getString("emp_name") + " | " +
                                "Date: " + rs.getTimestamp("created_at"));
            }
            if (!found) {
                System.out.println("No pending reviews from team.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void provideFeedback(int reviewId, int managerId, String feedback, int rating) {
        String sql = """
                    UPDATE performance_reviews pr
                    JOIN employees e ON pr.emp_id = e.emp_id
                    SET pr.manager_feedback = ?, pr.manager_rating = ?, pr.status = 'REVIEWED'
                    WHERE pr.review_id = ? AND e.manager_id = ? AND pr.status = 'SUBMITTED'
                """;
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, feedback);
            ps.setInt(2, rating);
            ps.setInt(3, reviewId);
            ps.setInt(4, managerId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println(" Feedback submitted");

                int empId = getEmpIdByReview(reviewId);
                if (empId != 0) {
                    notificationDAO.addNotification(empId, "Your manager has reviewed your performance document.");
                }
            } else {
                System.out.println(" Review not found, already reviewed, or unauthorized.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getEmpIdByReview(int reviewId) {
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn
                        .prepareStatement("SELECT emp_id FROM performance_reviews WHERE review_id=?")) {
            ps.setInt(1, reviewId);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("emp_id");
        } catch (Exception e) {
        }
        return 0;
    }
}
