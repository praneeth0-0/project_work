package org.example.admin;

import java.util.Scanner;
import org.example.dao.EmployeeDAO;
import org.example.dao.NotificationDAO;

public class AdminMenu {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final org.example.dao.SystemConfigDAO systemConfigDAO = new org.example.dao.SystemConfigDAO();
    private final org.example.dao.AuditDAO auditDAO = new org.example.dao.AuditDAO();
    private final org.example.dao.GeneralDAO generalDAO = new org.example.dao.GeneralDAO();
    private final org.example.dao.LeaveDAO leaveDAO = new org.example.dao.LeaveDAO();

    public void start(Scanner sc, int adminId) {

        System.out.println("Logged in Admin ID: " + adminId);

        while (true) {
            System.out.println("\n=====* ADMIN MENU *=====");
            System.out.println("1. Add Employee");
            System.out.println("2. View Employees");
            System.out.println("3. Re/Deactivate Employee");
            System.out.println("4. View Notifications");
            System.out.println("5. Update Employee information");
            System.out.println("6. Search Employee");
            System.out.println("7. System Configuration & Logs");
            System.out.println("8. Announcements & Setup");
            System.out.println("9. Leave Management");
            System.out.println("10. Logout");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1: {
                    System.out.print("Enter emp code: ");
                    String empCode = sc.nextLine();

                    System.out.print("Enter name: ");
                    String empName = sc.nextLine();

                    System.out.print("Enter email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter password: ");
                    String password = sc.nextLine();

                    String role;
                    while (true) {
                        System.out.print("Enter role (ADMIN/MANAGER/EMPLOYEE): ");
                        role = sc.nextLine().trim().toUpperCase();
                        if (role.equals("ADMIN") || role.equals("MANAGER") || role.equals("EMPLOYEE")) {
                            break;
                        }
                        System.out.println("Please select the given roles");
                    }

                    System.out.print("Enter manager ID (or 0 if none): ");
                    int mgr = sc.nextInt();
                    Integer managerId = (mgr == 0) ? null : mgr;
                    sc.nextLine();

                    System.out.print("Enter department ID (or 0): ");
                    int dep = sc.nextInt();
                    Integer departmentId = (dep == 0) ? null : dep;
                    sc.nextLine();

                    System.out.print("Enter designation ID (or 0): ");
                    int des = sc.nextInt();
                    Integer designationId = (des == 0) ? null : des;
                    sc.nextLine();

                    System.out.print("Enter phone: ");
                    String phone = sc.nextLine();

                    System.out.print("Enter address: ");
                    String address = sc.nextLine();

                    System.out.print("Enter DOB (yyyy-mm-dd): ");
                    String dobStr = sc.nextLine();
                    java.sql.Date dob = java.sql.Date.valueOf(dobStr);

                    System.out.print("Enter Joining Date (yyyy-mm-dd): ");
                    String joinStr = sc.nextLine();
                    java.sql.Date joiningDate = java.sql.Date.valueOf(joinStr);

                    employeeDAO.addEmployee(
                            empCode,
                            empName,
                            email,
                            password,
                            role,
                            managerId,
                            departmentId,
                            designationId,
                            phone,
                            address,
                            dob,
                            joiningDate);
                    break;
                }

                case 2: {
                    employeeDAO.showAllEmployees();
                    break;
                }

                case 3: {
                    System.out.print("Enter Employee ID: ");
                    int empId = sc.nextInt();

                    System.out.print("Enter status (1 = Activate, 0 = Deactivate): ");
                    int status = sc.nextInt();
                    sc.nextLine();
                    boolean isActive = (status == 1);

                    employeeDAO.deactivateEmployee(empId, isActive);
                    break;
                }

                case 4:
                    notificationDAO.viewNotifications(adminId);
                    break;

                case 5: {
                    System.out.print("Enter Employee ID: ");
                    int empId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter new name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter phone: ");
                    String phone = sc.nextLine();

                    System.out.print("Enter address: ");
                    String address = sc.nextLine();

                    System.out.print("Enter department ID (or 0): ");
                    int dep = sc.nextInt();
                    Integer deptId = (dep == 0) ? null : dep;

                    System.out.print("Enter designation ID (or 0): ");
                    int des = sc.nextInt();
                    Integer desigId = (des == 0) ? null : des;
                    sc.nextLine();

                    System.out.print("Enter manager ID (or 0 if none): ");
                    int mgr = sc.nextInt();
                    Integer managerId = (mgr == 0) ? null : mgr;
                    sc.nextLine();

                    System.out.print("Enter role (ADMIN/MANAGER/EMPLOYEE): ");
                    String role = sc.nextLine();

                    employeeDAO.updateEmployeeDetails(
                            empId,
                            name,
                            phone,
                            address,
                            deptId,
                            desigId,
                            managerId,
                            role);

                    break;
                }
                case 6: {
                    System.out.println("""
                                Search By:
                                1. Employee ID
                                2. Name
                                3. Department
                                4. Designation
                            """);

                    System.out.print("Choose option: ");
                    int searchchoice = sc.nextInt();
                    sc.nextLine();

                    Integer empId = null;
                    String name = null;
                    Integer deptId = null;
                    Integer desigId = null;

                    switch (searchchoice) {

                        case 1:
                            System.out.print("Enter Employee ID: ");
                            empId = sc.nextInt();
                            break;

                        case 2:
                            System.out.print("Enter name: ");
                            name = sc.nextLine();
                            break;

                        case 3:
                            System.out.print("Enter Department ID: ");
                            deptId = sc.nextInt();
                            break;

                        case 4:
                            System.out.print("Enter Designation ID: ");
                            desigId = sc.nextInt();
                            break;

                        default:
                            System.out.println("Invalid option");
                            break;
                    }

                    employeeDAO.searchEmployees(empId, name, deptId, desigId);
                    break;
                }

                case 7:
                    handleSystemConfig(sc);
                    break;

                case 8:
                    handleAnnouncements(sc, adminId);
                    break;

                case 9:
                    handleLeaveManagement(sc);
                    break;

                case 10:
                    System.out.println("Logged out");
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private void handleAnnouncements(Scanner sc, int adminId) {
        while (true) {
            System.out.println("\n--- ANNOUNCEMENTS & EVENTS ---");
            System.out.println("1. Post Announcement");
            System.out.println("2. View Announcements");
            System.out.println("3. View Upcoming Birthdays");
            System.out.println("4. Back");
            System.out.print("Choose: ");
            int ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                System.out.print("Title: ");
                String t = sc.nextLine();
                System.out.print("Message: ");
                String m = sc.nextLine();
                generalDAO.postAnnouncement(adminId, t, m);
                auditDAO.logAction(adminId, "POSTED_ANNOUNCEMENT", "Title: " + t);
            } else if (ch == 2)
                generalDAO.viewAnnouncements();
            else if (ch == 3)
                generalDAO.viewUpcomingBirthdays();
            else
                return;
        }
    }

    private void handleSystemConfig(Scanner sc) {
        while (true) {
            System.out.println("\n--- SYSTEM CONFIGURATION ---");
            System.out.println("1. View Departments");
            System.out.println("2. Add Department");
            System.out.println("3. View Designations");
            System.out.println("4. Add Designation");
            System.out.println("5. View Audit Logs");
            System.out.println("6. Back to Admin Menu");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    systemConfigDAO.viewDepartments();
                    break;
                case 2:
                    System.out.print("Enter department name: ");
                    String depName = sc.nextLine();
                    systemConfigDAO.addDepartment(depName);
                    break;
                case 3:
                    systemConfigDAO.viewDesignations();
                    break;
                case 4:
                    System.out.print("Enter designation name: ");
                    String desName = sc.nextLine();
                    systemConfigDAO.addDesignation(desName);
                    break;
                case 5:
                    auditDAO.viewAuditLogs();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }

    private void handleLeaveManagement(Scanner sc) {
        while (true) {
            System.out.println("\n--- LEAVE MANAGEMENT ---");
            System.out.println("1. View Employee Leave Balance");
            System.out.println("2. Update/Pro-rate Leave Balance");
            System.out.println("3. Revoke/Cancel Leave");
            System.out.println("4. Report: Leaves by Department");
            System.out.println("5. Report: Leaves by Employee");
            System.out.println("6. Back to Admin Menu");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter Employee ID: ");
                    int empId = sc.nextInt();
                    leaveDAO.viewLeaveBalance(empId);
                    break;
                case 2:
                    System.out.print("Enter Employee ID: ");
                    int eId = sc.nextInt();
                    System.out.print("Enter Leave Type ID (1-CL, 2-SL, 3-PL): ");
                    int lId = sc.nextInt();
                    System.out.print("Enter New Available Days: ");
                    int newBal = sc.nextInt();
                    sc.nextLine();

                    leaveDAO.updateLeaveBalance(eId, lId, newBal);
                    auditDAO.logAction(eId, "UPDATE_LEAVE_BALANCE",
                            "Set leave type " + lId + " to " + newBal + " days");
                    break;
                case 3:
                    System.out.print("Enter Leave ID to Revoke/Cancel: ");
                    int levId = sc.nextInt();
                    sc.nextLine();
                    leaveDAO.adminRevokeLeave(levId);
                    auditDAO.logAction(1, "REVOKE_LEAVE", "Revoked/Cancelled leave ID " + levId);
                    break;
                case 4:
                    leaveDAO.leaveReportByDepartment();
                    break;
                case 5:
                    leaveDAO.leaveReportByEmployee();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }
}
