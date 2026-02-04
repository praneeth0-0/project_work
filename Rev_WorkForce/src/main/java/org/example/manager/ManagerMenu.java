package org.example.manager;

import java.util.Scanner;
import org.example.dao.EmployeeDAO;
import org.example.dao.NotificationDAO;

public class ManagerMenu {

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final org.example.dao.PerformanceDAO performanceDAO = new org.example.dao.PerformanceDAO();
    private final org.example.dao.GeneralDAO generalDAO = new org.example.dao.GeneralDAO();
    private final org.example.dao.LeaveDAO leaveDAO = new org.example.dao.LeaveDAO();
    private final org.example.employee.EmployeeMenu employeeMenu = new org.example.employee.EmployeeMenu();

    public void start(Scanner sc, int managerId) {

        System.out.println("Logged in Manager ID: " + managerId);

        while (true) {
            System.out.println("\n===== MANAGER MENU =====");
            System.out.println("1. View Direct Reportees");
            System.out.println("2. View Pending Leave Requests");
            System.out.println("3. View Team Leave Balance");
            System.out.println("4. Approve / Reject Leave");
            System.out.println("5. View Team Member Profile");
            System.out.println("6. View Notifications");
            System.out.println("7. Performance Management");
            System.out.println("8. Company Bulletin & Events");
            System.out.println("9. [My Employee Dashboard]");
            System.out.println("10. Logout");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    employeeDAO.viewDirectReportees(managerId);
                    break;
                case 2:
                    leaveDAO.viewPendingLeavesForManager(managerId);
                    break;

                case 3:
                    leaveDAO.viewTeamLeaveBalance(managerId);
                    break;

                case 4:
                    System.out.print("Enter Leave ID: ");
                    int leaveId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Approve or Reject (A/R): ");
                    String choiceStr = sc.nextLine().toUpperCase();

                    String decision;
                    if (choiceStr.equals("A")) {
                        decision = "APPROVED";
                    } else if (choiceStr.equals("R")) {
                        decision = "REJECTED";
                    } else {
                        System.out.println("Invalid choice");
                        break;
                    }

                    leaveDAO.updateLeaveStatus(leaveId, managerId, decision);
                    break;

                case 5:
                    System.out.print("Enter Employee ID: ");
                    int empId = sc.nextInt();
                    sc.nextLine();

                    employeeDAO.viewTeamMemberProfile(managerId, empId);
                    break;

                case 6:
                    notificationDAO.viewNotifications(managerId);
                    break;

                case 7:
                    handlePerformance(sc, managerId);
                    break;

                case 8:
                    handleBulletin(sc);
                    break;

                case 9:
                    employeeMenu.start(sc, managerId, true);
                    break;

                case 10:
                    System.out.println("Logged out");
                    return;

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

    private void handlePerformance(Scanner sc, int managerId) {
        while (true) {
            System.out.println("\n--- TEAM PERFORMANCE MANAGEMENT ---");
            System.out.println("1. View Pending Reviews");
            System.out.println("2. Provide Feedback & Rating");
            System.out.println("3. Back");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    performanceDAO.viewTeamReviews(managerId);
                    break;
                case 2:
                    System.out.print("Enter Review ID: ");
                    int reviewId = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Feedback: ");
                    String feedback = sc.nextLine();
                    System.out.print("Enter Rating (1-5): ");
                    int rating = sc.nextInt();
                    sc.nextLine();
                    performanceDAO.provideFeedback(reviewId, managerId, feedback, rating);
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }
}
