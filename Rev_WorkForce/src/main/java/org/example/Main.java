package org.example;

import java.util.Scanner;
import org.example.dao.LoginDAO;
import org.example.admin.AdminMenu;
import org.example.employee.EmployeeMenu;
import org.example.manager.ManagerMenu;
import org.example.model.AuthResult;

public class Main {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        LoginDAO loginDAO = new LoginDAO();

        logger.info("Enter email: ");
        String email = sc.nextLine();

        logger.info("Enter password: ");
        String password = sc.nextLine();

        AuthResult auth = loginDAO.login(email, password);

        if (auth == null) {
            logger.warning("Login failed or invalid credentials.");
            return;
        }

        if (auth.getRole().equals("ADMIN")) {
            new AdminMenu().start(sc, auth.getEmpId());
        } else if (auth.getRole().equals("MANAGER")) {
            new ManagerMenu().start(sc, auth.getEmpId());
        } else if (auth.getRole().equals("EMPLOYEE")) {
            new EmployeeMenu().start(sc, auth.getEmpId(), false);
        }
    }
}
