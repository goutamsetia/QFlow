package com.qflow.notifications;

import java.util.Scanner;

public class NotificationMenu {

    public void showMenu(Scanner sc) {

        NotificationDAO dao = new NotificationDAO();

        int choice;

        do {

            System.out.println("\n======================================");
            System.out.println("       QFLOW ADMIN NOTIFICATIONS");
            System.out.println("======================================");

            System.out.println("Unread Notifications: "
                    + dao.getUnreadCount());

            System.out.println("\n1. View All Notifications");
            System.out.println("2. Mark Notification as Read");
            System.out.println("3. Check Unread Count");
            System.out.println("0. Back to Admin Menu");

            System.out.print("\nEnter your choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    dao.displayNotifications();
                    break;

                case 2:

                    System.out.print("Enter Notification ID: ");

                    int id = sc.nextInt();
                    sc.nextLine();

                    dao.markAsRead(id);
                    break;

                case 3:

                    int count = dao.getUnreadCount();

                    System.out.println("\nUnread Notifications: "
                            + count);
                    break;

                case 0:

                    System.out.println(
                            "Returning to Admin Menu...");
                    break;

                default:

                    System.out.println(
                            "Invalid choice! Try again.");
            }
        } while (choice != 0);
    }
}
