package com.qflow.app;

import java.util.Scanner;
import com.qflow.customer.CustomerMenu;
import com.qflow.service.ServiceMenu;
import com.qflow.token.TokenMenu;
import com.qflow.queue.QueueMenu;
import com.qflow.reports.ReportsMenu;
import com.qflow.admin.AdminMenu;
import com.qflow.notifications.NotificationMenu;
import com.qflow.notifications.NotificationMonitor;
import com.qflow.ui.TerminalUI;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Startup QFLOW splash screen before anything starts
        TerminalUI.showSplashScreen(sc);

        AdminMenu adminMenu = new AdminMenu();

        boolean loggedIn = adminMenu.showMenu(sc);

        if (!loggedIn) {
            sc.close();
            return;
        }

        CustomerMenu customerMenu = new CustomerMenu();
        ServiceMenu serviceMenu = new ServiceMenu();
        TokenMenu tokenMenu = new TokenMenu();
        QueueMenu queueMenu = new QueueMenu();
        ReportsMenu reportsMenu = new ReportsMenu();
        NotificationMonitor notificationMonitor = new NotificationMonitor();

        notificationMonitor.startMonitoring();
        NotificationMenu notificationMenu = new NotificationMenu();

        int choice;

        TerminalUI.printCompactBanner();
        TerminalUI.showSpinner("Initializing QFlow Modules", 300);
        TerminalUI.printSuccess("Welcome! QFlow System is up and running.");

        do {

            TerminalUI.printHeader(TerminalUI.Theme.MAIN, "QFLOW MAIN MENU", "Select a module to manage operations");
            TerminalUI.printMenuLead("Please select an option below:");

            TerminalUI.printMenuOption(1, "Customer Management", "Add, view, search, import customers");
            TerminalUI.printMenuOption(2, "Service Management", "Configure services & wait times");
            TerminalUI.printMenuOption(3, "Token Management", "Generate, track, export tokens");
            TerminalUI.printMenuOption(4, "Queue Management", "Call next token & manage counters");
            TerminalUI.printMenuOption(5, "Reports & Analytics", "Summaries, trends & performance");
            TerminalUI.printMenuOption(6, "Admin Notifications", "Alerts & unread messages");
            TerminalUI.printMenuOption(0, "Exit Application");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-6): ");

            switch (choice) {

                case 1:
                    TerminalUI.printInfo("Opening Customer Management...");
                    customerMenu.showMenu(sc);
                    break;

                case 2:
                    TerminalUI.printInfo("Opening Service Management...");
                    serviceMenu.showMenu(sc);
                    break;

                case 3:
                    TerminalUI.printInfo("Opening Token Management...");
                    tokenMenu.showMenu(sc);
                    break;

                case 4:
                    queueMenu.showMenu(sc);
                    break;

                case 5:
                    reportsMenu.showMenu(sc);
                    break;

                case 6:
                    notificationMenu.showMenu(sc);
                    break;

                case 0:
                    TerminalUI.printGoodbye();
                    break;

                default:
                    TerminalUI.printError("Invalid choice! Please select between 0 and 6.");
            }

        } while (choice != 0);

        notificationMonitor.stopMonitoring();
        sc.close();
    }
}
