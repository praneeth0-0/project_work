package org.example.dao;

import org.example.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SystemConfigDAO {

    public void addDepartment(String name) {
        String sql = "INSERT INTO departments (department_name) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println(" Department added: " + name);
        } catch (Exception e) {
            System.out.println(" Error adding department: " + e.getMessage());
        }
    }

    public void viewDepartments() {
        String sql = "SELECT * FROM departments";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---- DEPARTMENTS ----");
            while (rs.next()) {
                System.out.println(rs.getInt("department_id") + " | " + rs.getString("department_name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addDesignation(String name) {
        String sql = "INSERT INTO designations (designation_name) VALUES (?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println(" Designation added: " + name);
        } catch (Exception e) {
            System.out.println(" Error adding designation: " + e.getMessage());
        }
    }

    public void viewDesignations() {
        String sql = "SELECT * FROM designations";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            System.out.println("\n---- DESIGNATIONS ----");
            while (rs.next()) {
                System.out.println(rs.getInt("designation_id") + " | " + rs.getString("designation_name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
