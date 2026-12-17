package com.qflow.notifications;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class NotificationMenu {

    public void showMenu(Scanner sc) {

        NotificationDAO dao = new NotificationDAO();

        int choice;

        do {

            TerminalUI.printHeader(TerminalUI.Theme.NOTIFICATIONS, "QFLOW ADMIN NOTIFICATIONS", "System alerts & queue warnings");

            int unread = dao.getUnreadCount();
            String unreadDisplay = unread >= 0
                    ? (unread > 0 ? TerminalUI.AMBER + TerminalUI.BOLD + unread + " unread" + TerminalUI.RESET
                                  : TerminalUI.EMERALD + "0 unread" + TerminalUI.RESET)
                    : TerminalUI.SLATE + "unavailable" + TerminalUI.RESET;
            System.out.println("\n  " + TerminalUI.CYAN + "Inbox Status: " + TerminalUI.RESET + unreadDisplay);

            TerminalUI.printMenuLead("Select an action:");

            TerminalUI.printMenuOption(1, "View All Notifications");
            TerminalUI.printMenuOption(2, "Mark Notification as Read");
            TerminalUI.printMenuOption(3, "Check Unread Count");
            TerminalUI.printMenuOption(0, "Back to Main Menu");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-3): ");

            switch (choice) {

                case 1:
                    dao.displayNotifications();
                    break;

                case 2:
                    int id = TerminalUI.readInt(sc, "Enter Notification ID: ");
                    dao.markAsRead(id);
                    break;

                case 3:
                    int count = dao.getUnreadCount();
                    if (count >= 0) {
                        TerminalUI.printInfo("Unread Notifications: " + TerminalUI.AMBER + TerminalUI.BOLD + count + TerminalUI.RESET);
                    }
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
