package com.qflow.admin;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class AdminMenu {

    public boolean showMenu(Scanner sc) {

        AdminDAO dao = new AdminDAO();

        while (true) {

            TerminalUI.printHeader(TerminalUI.Theme.ADMIN, "QFLOW • ADMIN PORTAL", "Administrator Authentication & Access");
            TerminalUI.printMenuLead("Welcome to QFlow Administration:");

            TerminalUI.printMenuOption(1, "Register New Admin", "Create an administrator account");
            TerminalUI.printMenuOption(2, "Admin Login", "Sign in to QFlow dashboard");
            TerminalUI.printMenuOption(0, "Exit Application");

            TerminalUI.printMenuDivider();

            int choice = TerminalUI.readInt(sc, "Enter your choice (0-2): ");

            switch (choice) {

                case 1:
                    TerminalUI.printSection(TerminalUI.Theme.ADMIN, "ADMIN REGISTRATION");

                    String name = TerminalUI.readLine(sc, "Enter Full Name: ");
                    String username = TerminalUI.readLine(sc, "Enter Username: ");
                    String password = TerminalUI.readLine(sc, "Enter Password: ");

                    if (dao.registerAdmin(username, password, name)) {
                        TerminalUI.printSuccess("Admin registered successfully!");
                    } else {
                        TerminalUI.printError("Admin registration failed!");
                    }
                    break;

                case 2:
                    TerminalUI.printSection(TerminalUI.Theme.ADMIN, "ADMIN LOGIN");

                    String loginUsername = TerminalUI.readLine(sc, "Enter Username: ");
                    String loginPassword = TerminalUI.readLine(sc, "Enter Password: ");

                    TerminalUI.showSpinner("Verifying administrator credentials", 280);

                    if (dao.loginAdmin(loginUsername, loginPassword)) {
                        TerminalUI.printSuccess("Login Successful! Welcome to QFlow Administration.", true);
                        return true;
                    } else {
                        TerminalUI.printError("Invalid username or password!");
                    }
                    break;

                case 0:
                    TerminalUI.printGoodbye();
                    return false;

                default:
                    TerminalUI.printError("Invalid choice! Please try again.");
            }
        }
    }
}
