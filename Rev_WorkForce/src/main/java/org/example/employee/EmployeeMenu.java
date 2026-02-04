package org.example.employee;

import java.util.Scanner;
import org.example.dao.EmployeeDAO;
import org.example.dao.NotificationDAO;

public class EmployeeMenu {
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final org.example.dao.PerformanceDAO performanceDAO = new org.example.dao.PerformanceDAO();
    private final org.example.dao.GeneralDAO generalDAO = new org.example.dao.GeneralDAO();
    private final org.example.dao.LeaveDAO leaveDAO = new org.example.dao.LeaveDAO();

    public void start(Scanner sc, int empId, boolean isSubMenu) {

        System.out.println("Logged in employee ID: " + empId);

        while (true) {
            System.out.println("\n===== EMPLOYEE MENU =====");
            System.out.println("1. View Profile");
            System.out.println("2. Edit Profile");
            System.out.println("3. Apply Leave");
            System.out.println("4. View Leave Status");
            System.out.println("5. View Leave Balance");
            System.out.println("6. View Reporting Manager");
            System.out.println("7. Cancel Leave");

            if (!isSubMenu) {
                System.out.println("8. View Notifications");
                System.out.println("9. Performance Management");
                System.out.println("10. Company Bulletin & Events");
                System.out.println("11. Logout");
            } else {
                System.out.println("8. Performance Management");
                System.out.println("9. Back to Manager Menu");
            }

            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    employeeDAO.viewEmployeeProfile(empId);
                    break;
                case 2:
                    System.out.print("Enter new name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter new phone: ");
                    String phone = sc.nextLine();
                    System.out.print("Enter new address: ");
                    String address = sc.nextLine();
                    employeeDAO.updateOwnProfile(empId, name, phone, address);
                    break;
                case 3:
                    System.out.print("Enter leave type id (1-CL, 2-SL, 3-PL): ");
                    int leaveTypeId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter start date (yyyy-mm-dd): ");
                    String startDate = sc.nextLine();
                    System.out.print("Enter end date (yyyy-mm-dd): ");
                    String endDate = sc.nextLine();
                    System.out.print("Enter reason: ");
                    String reason = sc.nextLine();
                    leaveDAO.applyLeave(empId, leaveTypeId, startDate, endDate, reason);
                    break;
                case 4:
                    leaveDAO.viewLeaveStatus(empId);
                    break;
                case 5:
                    leaveDAO.viewLeaveBalance(empId);
                    break;
                case 6:
                    employeeDAO.viewReportingManager(empId);
                    break;
                case 7:
                    System.out.print("Enter Leave ID to cancel: ");
                    int leaveId = sc.nextInt();
                    sc.nextLine();
                    leaveDAO.cancelLeave(empId, leaveId);
                    break;
                case 8:
                    if (!isSubMenu) {
                        notificationDAO.viewNotifications(empId);
                    } else {
                        handlePerformance(sc, empId);
                    }
                    break;
                case 9:
                    if (!isSubMenu) {
                        handlePerformance(sc, empId);
                    } else {
                        System.out.println("Returning to Manager Menu...");
                        return;
                    }
                    break;
                case 10:
                    if (!isSubMenu) {
                        handleBulletin(sc);
                    } else {
                        System.out.println("Invalid choice");
                    }
                    break;
                case 11:
                    if (!isSubMenu) {
                        System.out.println("Logged out");
                        return;
                    } else {
                        System.out.println("Invalid choice");
                    }
                    break;
                default:
                    System.out.println("Invalid choice");
            }

        }
    }

    private void handleBulletin(Scanner sc) {
        generalDAO.viewAnnouncements();
        generalDAO.viewUpcomingBirthdays();
        generalDAO.viewWorkAnniversaries();
        System.out.println("\nPress Enter to return...");
        sc.nextLine();
    }

    private void handlePerformance(Scanner sc, int empId) {
        while (true) {
            System.out.println("\n--- PERFORMANCE MANAGEMENT ---");
            System.out.println("1. Submit Performance Review");
            System.out.println("2. View My Reviews");
            System.out.println("3. Set New Goal");
            System.out.println("4. View My Goals");
            System.out.println("5. Update Goal Progress");
            System.out.println("6. Back");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("Enter your key achievements:");
                    String achievements = sc.nextLine();
                    System.out.println("Enter areas of improvement:");
                    String areas = sc.nextLine();
                    System.out.print("Rate yourself (1-5): ");
                    int rating = sc.nextInt();
                    sc.nextLine();
                    performanceDAO.submitHeightPerformanceReview(empId, achievements, areas, rating);
                    break;
                case 2:
                    performanceDAO.viewMyReviews(empId);
                    break;
                case 3:
                    System.out.print("Enter goal description: ");
                    String desc = sc.nextLine();
                    System.out.print("Enter deadline (yyyy-mm-dd): ");
                    String deadline = sc.nextLine();
                    System.out.print("Enter priority (HIGH/MEDIUM/LOW): ");
                    String prio = sc.nextLine();
                    performanceDAO.addGoal(empId, desc, deadline, prio);
                    break;
                case 4:
                    performanceDAO.viewMyGoals(empId);
                    break;
                case 5:
                    System.out.print("Enter Goal ID: ");
                    int goalId = sc.nextInt();
                    System.out.print("Enter progress (0-100): ");
                    int prog = sc.nextInt();
                    sc.nextLine();
                    performanceDAO.updateGoalProgress(goalId, prog);
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }
}
