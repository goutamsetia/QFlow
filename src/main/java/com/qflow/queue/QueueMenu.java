package com.qflow.queue;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class QueueMenu {

    public void showMenu(Scanner sc) {

        QueueDAO dao = new QueueDAO();
        int choice;

        do {
            TerminalUI.printHeader(TerminalUI.Theme.QUEUE, "QUEUE MANAGEMENT", "Live waiting queue & counter dispatch");
            TerminalUI.printMenuLead("Select a queue operation:");

            TerminalUI.printMenuOption(1, "View Current Queue");
            TerminalUI.printMenuOption(2, "Call Next Token");
            TerminalUI.printMenuOption(3, "View Serving Tokens");
            TerminalUI.printMenuOption(4, "Complete Service");
            TerminalUI.printMenuOption(0, "Back to Main Menu");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-4): ");

            switch (choice) {

                case 1:
                    dao.viewCurrentQueue();
                    break;

                case 2:
                    int counterId = TerminalUI.readInt(sc, "Enter Counter ID: ");
                    TerminalUI.showSpinner("Dispatching next priority token", 240);
                    dao.callNextToken(counterId);
                    break;

                case 3:
                    dao.viewServingTokens();
                    break;

                case 4:
                    int tokenId = TerminalUI.readInt(sc, "Enter Token ID to complete service: ");
                    dao.completeService(tokenId);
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
