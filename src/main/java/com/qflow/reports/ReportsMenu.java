package com.qflow.reports;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class ReportsMenu {

    public void showMenu(Scanner sc) {

        ReportsDAO dao = new ReportsDAO();

        int choice;

        do {
            TerminalUI.printHeader(TerminalUI.Theme.REPORTS, "REPORTS & ANALYTICS", "Queue summaries, durations & counter insights");
            TerminalUI.printMenuLead("Choose a report to generate:");

            TerminalUI.printMenuOption(1, "Token Summary Report");
            TerminalUI.printMenuOption(2, "Service-wise Token Report");
            TerminalUI.printMenuOption(3, "Daily Token Report");
            TerminalUI.printMenuOption(4, "Average Service Time Report");
            TerminalUI.printMenuOption(5, "Priority-wise Token Report");
            TerminalUI.printMenuOption(6, "Counter Performance Report");
            TerminalUI.printMenuOption(7, "Generate All Reports (Parallel)");
            TerminalUI.printMenuOption(0, "Back to Main Menu");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-7): ");

            switch (choice) {

                case 1:
                    dao.getTokenSummary();
                    break;
                case 2:
                    dao.getServiceWiseReport();
                    break;
                case 3:
                    dao.getDailyTokenReport();
                    break;
                case 4:
                    dao.getAverageServiceTime();
                    break;
                case 5:
                    dao.getPriorityWiseReport();
                    break;
                case 6:
                    dao.getCounterPerformanceReport();
                    break;
                case 7:
                    TerminalUI.showProgressBar("Running Parallel Report Engine", 320);
                    dao.generateAllReportsParallel();
                    break;
                case 0:
                    TerminalUI.printInfo("Returning to Main Menu...");
                    break;
                default:
                    TerminalUI.printError("Invalid choice! Try again.");
            }

        } while (choice != 0);
    }
}
