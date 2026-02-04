package org.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.example.model.AuthResult;
import org.example.util.DBConnection;

public class LoginDAO {

    public AuthResult login(String email, String password) {

        String sql = """
                    SELECT e.emp_id, e.emp_name, e.emp_role
                    FROM employees e
                    JOIN employee_login l ON e.emp_id = l.emp_id
                    WHERE e.email = ?
                      AND l.password_hash = ?
                      AND e.is_active = TRUE
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println(" Login successful");
                System.out.println("Welcome " + rs.getString("emp_name"));

                int empId = rs.getInt("emp_id");
                String role = rs.getString("emp_role");

                return new AuthResult(empId, role);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println(" Invalid credentials");
        return null;
    }
}
