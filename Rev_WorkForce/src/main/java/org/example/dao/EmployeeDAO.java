package org.example.dao;

import java.sql.*;

import org.example.util.DBConnection;

public class EmployeeDAO {

    public void showAllEmployees() {

        String sql = "SELECT emp_id, emp_name, email FROM employees where is_active=TRUE";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();) {

            System.out.println("---- Employees ----");

            while (rs.next()) {
                int id = rs.getInt("emp_id");
                String name = rs.getString("emp_name");
                String email = rs.getString("email");

                System.out.println(id + " | " + name + " | " + email);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addEmployeeSimple(String name, String email) {

        String empSql = """
                    INSERT INTO employees (emp_name, email)
                    VALUES (?, ?)
                """;

        String balanceSql = """
                    INSERT INTO leave_balance (emp_id, leave_type_id, available_days)
                    SELECT ?, leave_type_id, max_days
                    FROM leave_types
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            PreparedStatement ps = conn.prepareStatement(
                    empSql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (!rs.next()) {
                conn.rollback();
                System.out.println(" Failed to create employee");
                return;
            }

            int empId = rs.getInt(1);

            PreparedStatement ps2 = conn.prepareStatement(balanceSql);
            ps2.setInt(1, empId);
            ps2.executeUpdate();

            conn.commit();

            System.out.println(" Employee added with leave balance initialized");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addEmployee(
            String empCode,
            String empName,
            String email,
            String password,
            String role,
            Integer managerId,
            Integer departmentId,
            Integer designationId,
            String phone,
            String address,
            java.sql.Date dob,
            java.sql.Date joiningDate) {
        String empSql = """
                    INSERT INTO employees
                    (emp_code, emp_name, email, emp_role, manager_id,
                     department_id, designation_id, ph_no, address,
                     dob, joining_date, is_active)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, true)
                """;

        String loginSql = """
                    INSERT INTO employee_login (emp_id, password_hash)
                    VALUES (?, ?)
                """;

        String balanceSql = """
                    INSERT INTO leave_balance (emp_id, leave_type_id, available_days)
                    SELECT ?, leave_type_id, max_days
                    FROM leave_types
                """;

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            PreparedStatement ps1 = conn.prepareStatement(
                    empSql, PreparedStatement.RETURN_GENERATED_KEYS);

            ps1.setString(1, empCode);
            ps1.setString(2, empName);
            ps1.setString(3, email);
            ps1.setString(4, role);
            ps1.setObject(5, managerId);
            ps1.setObject(6, departmentId);
            ps1.setObject(7, designationId);
            ps1.setString(8, phone);
            ps1.setString(9, address);
            ps1.setDate(10, dob);
            ps1.setDate(11, joiningDate);

            ps1.executeUpdate();

            ResultSet rs = ps1.getGeneratedKeys();
            if (!rs.next()) {
                conn.rollback();
                throw new RuntimeException("Failed to create employee");
            }

            int empId = rs.getInt(1);

            PreparedStatement ps2 = conn.prepareStatement(loginSql);
            ps2.setInt(1, empId);
            ps2.setString(2, password);
            ps2.executeUpdate();

            PreparedStatement ps3 = conn.prepareStatement(balanceSql);
            ps3.setInt(1, empId);
            ps3.executeUpdate();

            conn.commit();

            System.out.println(" Employee added successfully with login & leave balance");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateEmployeeDetails(
            int empId,
            String name,
            String phone,
            String address,
            Integer departmentId,
            Integer designationId,
            Integer managerId,
            String role) {
        String sql = """
                UPDATE employees
                SET emp_name = ?,
                    ph_no = ?,
                    address = ?,
                    department_id = ?,
                    designation_id = ?,
                    manager_id = ?,
                    emp_role = ?
                WHERE emp_id = ?
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setObject(4, departmentId);
            ps.setObject(5, designationId);
            ps.setObject(6, managerId);
            ps.setString(7, role);
            ps.setInt(8, empId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println(" Employee updated successfully");
            } else {
                System.out.println(" Employee not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateOwnProfile(int empId, String name, String phone, String address) {

        String sql = """
                    UPDATE employees
                    SET emp_name = ?,
                        ph_no = ?,
                        address = ?
                    WHERE emp_id = ?
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setInt(4, empId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println(" Profile updated successfully");
            } else {
                System.out.println(" Profile update failed");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deactivateEmployee(int empId, boolean isActive) {

        String sql = "UPDATE employees SET is_active = ? WHERE emp_id = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, isActive);
            ps.setInt(2, empId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println(
                        isActive
                                ? " Employee reactivated successfully"
                                : " Employee deactivated successfully");
            } else {
                System.out.println(" Employee not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewEmployeeProfile(int empId) {

        String sql = """
                    SELECT emp_id, emp_name, email, emp_role
                    FROM employees
                    WHERE emp_id = ? AND is_active = TRUE
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setInt(1, empId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n----- YOUR PROFILE -----");
                System.out.println("Employee ID : " + rs.getInt("emp_id"));
                System.out.println("Name        : " + rs.getString("emp_name"));
                System.out.println("Email       : " + rs.getString("email"));
                System.out.println("Role        : " + rs.getString("emp_role"));
            } else {
                System.out.println("Profile not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showManagerDetails(int empId) {

        String sql = """
                    SELECT m.emp_name, m.email, m.ph_no
                    FROM employees e
                    JOIN employees m ON e.manager_id = m.emp_id
                    WHERE e.emp_id = ?
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n---- REPORTING MANAGER ----");
                System.out.println("Name  : " + rs.getString("emp_name"));
                System.out.println("Email : " + rs.getString("email"));
                System.out.println("Phone : " + rs.getString("ph_no"));
            } else {
                System.out.println("\nNo reporting manager assigned");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Integer getManagerId(int empId) {

        String sql = "SELECT manager_id FROM employees WHERE emp_id = ?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int managerId = rs.getInt("manager_id");

                if (rs.wasNull()) {
                    return null;
                }
                return managerId;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public void searchEmployees(
            Integer empId,
            String name,
            Integer departmentId,
            Integer designationId) {

        StringBuilder sql = new StringBuilder("""
                    SELECT e.emp_id, e.emp_code, e.emp_name, e.email,
                           e.emp_role, e.is_active,
                           d.department_name,
                           g.designation_name
                    FROM employees e
                    LEFT JOIN departments d ON e.department_id = d.department_id
                    LEFT JOIN designations g ON e.designation_id = g.designation_id
                    WHERE 1 = 1
                """);

        if (empId != null) {
            sql.append(" AND e.emp_id = ?");
        }
        if (name != null) {
            sql.append(" AND e.emp_name LIKE ?");
        }
        if (departmentId != null) {
            sql.append(" AND e.department_id = ?");
        }
        if (designationId != null) {
            sql.append(" AND e.designation_id = ?");
        }

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (empId != null) {
                ps.setInt(index++, empId);
            }
            if (name != null) {
                ps.setString(index++, name + "%");
            }
            if (departmentId != null) {
                ps.setInt(index++, departmentId);
            }
            if (designationId != null) {
                ps.setInt(index++, designationId);
            }

            ResultSet rs = ps.executeQuery();

            System.out.println("\n---- SEARCH RESULTS ----");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("emp_id") + " | " +
                                rs.getString("emp_name") + " | " +
                                rs.getString("email") + " | " +
                                rs.getString("department_name") + " | " +
                                rs.getString("designation_name") + " | " +
                                rs.getString("emp_role") + " | " +
                                (rs.getBoolean("is_active") ? "ACTIVE" : "INACTIVE"));
            }

            if (!found) {
                System.out.println("No employees found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewDirectReportees(int managerId) {

        String sql = """
                    SELECT emp_id, emp_name, email, emp_role, is_active
                    FROM employees
                    WHERE manager_id = ?
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, managerId);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n---- DIRECT REPORTEES ----");

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                        rs.getInt("emp_id") + " | " +
                                rs.getString("emp_name") + " | " +
                                rs.getString("email") + " | " +
                                rs.getString("emp_role") + " | " +
                                (rs.getBoolean("is_active") ? "ACTIVE" : "INACTIVE"));
            }

            if (!found) {
                System.out.println("No direct reportees found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewReportingManager(int empId) {

        String sql = """
                    SELECT m.emp_id, m.emp_name, m.email, m.ph_no, m.emp_role
                    FROM employees e
                    JOIN employees m ON e.manager_id = m.emp_id
                    WHERE e.emp_id = ?
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n---- REPORTING MANAGER ----");
                System.out.println("ID    : " + rs.getInt("emp_id"));
                System.out.println("Name  : " + rs.getString("emp_name"));
                System.out.println("Email : " + rs.getString("email"));
                System.out.println("Phone : " + rs.getString("ph_no"));
                System.out.println("Role  : " + rs.getString("emp_role"));
            } else {
                System.out.println("No reporting manager assigned");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void viewTeamMemberProfile(int managerId, int empId) {

        String sql = """
                    SELECT emp_id, emp_name, email, ph_no, address,
                           emp_role, department_id, designation_id
                    FROM employees
                    WHERE emp_id = ? AND manager_id = ?
                """;

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.setInt(2, managerId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                System.out.println("\n---- EMPLOYEE PROFILE ----");
                System.out.println("ID: " + rs.getInt("emp_id"));
                System.out.println("Name: " + rs.getString("emp_name"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Phone: " + rs.getString("ph_no"));
                System.out.println("Address: " + rs.getString("address"));
                System.out.println("Role: " + rs.getString("emp_role"));
            } else {
                System.out.println(" Access denied or employee not found");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}