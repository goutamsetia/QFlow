package com.qflow.token;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class TokenMenu {

    public void showMenu(Scanner sc) {

        TokenDAO dao = new TokenDAO();

        int choice;

        do {

            TerminalUI.printHeader(TerminalUI.Theme.TOKEN, "TOKEN MANAGEMENT", "Issue, search, update, cancel & export tokens");
            TerminalUI.printMenuLead("What would you like to do?");

            TerminalUI.printMenuOption(1, "Generate New Token");
            TerminalUI.printMenuOption(2, "View All Tokens");
            TerminalUI.printMenuOption(3, "Search Token By ID");
            TerminalUI.printMenuOption(4, "View Tokens By Customer ID");
            TerminalUI.printMenuOption(5, "Update Token Status");
            TerminalUI.printMenuOption(6, "Cancel Token");
            TerminalUI.printMenuOption(7, "Export Tokens to CSV");
            TerminalUI.printMenuOption(0, "Back to Main Menu");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-7): ");

            switch (choice) {

                case 1:
                    TerminalUI.printSection(TerminalUI.Theme.TOKEN, "GENERATE NEW TOKEN");

                    int customerId = TerminalUI.readInt(sc, "Enter Customer ID: ");
                    int serviceId = TerminalUI.readInt(sc, "Enter Service ID: ");

                    TerminalUI.printInfo("Select Priority:");
                    TerminalUI.printMenuOption(1, "NORMAL", "Standard queue priority");
                    TerminalUI.printMenuOption(2, "SENIOR", "Elevated priority for seniors");
                    TerminalUI.printMenuOption(3, "EMERGENCY", "Highest priority dispatch");

                    int priorityChoice = TerminalUI.readInt(sc, "Enter choice (1-3): ");

                    String priority = null;
                    switch (priorityChoice) {
                        case 1:
                            priority = "NORMAL";
                            break;
                        case 2:
                            priority = "SENIOR";
                            break;
                        case 3:
                            priority = "EMERGENCY";
                            break;
                        default:
                            TerminalUI.printError("Invalid priority!");
                            break;
                    }

                    if (priority != null) {
                        dao.generateToken(customerId, serviceId, priority);
                    }
                    break;

                case 2:
                    dao.getAllTokens();
                    break;

                case 3:
                    int searchId = TerminalUI.readInt(sc, "Enter Token ID: ");
                    dao.getTokenById(searchId);
                    break;

                case 4:
                    int searchCustomerId = TerminalUI.readInt(sc, "Enter Customer ID: ");
                    dao.getTokensByCustomerId(searchCustomerId);
                    break;

                case 5:
                    TerminalUI.printSection(TerminalUI.Theme.TOKEN, "UPDATE TOKEN STATUS");

                    int updateId = TerminalUI.readInt(sc, "Enter Token ID: ");
                    boolean tokenExists = dao.getTokenById(updateId);

                    if (tokenExists) {
                        TerminalUI.printInfo("Select New Status:");
                        TerminalUI.printMenuOption(1, "WAITING");
                        TerminalUI.printMenuOption(2, "SERVING");
                        TerminalUI.printMenuOption(3, "COMPLETED");
                        TerminalUI.printMenuOption(4, "CANCELLED");

                        int statusChoice = TerminalUI.readInt(sc, "Enter choice (1-4): ");

                        String status = null;
                        switch (statusChoice) {
                            case 1:
                                status = "WAITING";
                                break;
                            case 2:
                                status = "SERVING";
                                break;
                            case 3:
                                status = "COMPLETED";
                                break;
                            case 4:
                                status = "CANCELLED";
                                break;
                            default:
                                TerminalUI.printError("Invalid status choice!");
                        }

                        if (status != null) {
                            dao.updateTokenStatus(updateId, status);
                        }
                    }
                    break;

                case 6:
                    TerminalUI.printSection(TerminalUI.Theme.TOKEN, "CANCEL TOKEN");

                    int cancelId = TerminalUI.readInt(sc, "Enter Token ID: ");
                    boolean exists = dao.getTokenById(cancelId);

                    if (exists) {
                        String confirmation = TerminalUI.readLine(sc, "Are you sure you want to cancel this token? (Y/N): ");

                        if (confirmation.equalsIgnoreCase("Y")) {
                            dao.cancelToken(cancelId);
                        } else {
                            TerminalUI.printWarning("Token cancellation cancelled.");
                        }
                    }
                    break;

                case 7:
                    TerminalUI.printSection(TerminalUI.Theme.TOKEN, "EXPORT TOKENS");
                    TerminalUI.showSpinner("Exporting tokens to CSV", 260);
                    dao.exportTokensToCSV();
                    break;

                case 0:
                    TerminalUI.printInfo("Returning to Main Menu...");
                    break;

                default:
                    TerminalUI.printError("Invalid choice! Please select between 0 and 7.");
            }

        } while (choice != 0);
    }
}
