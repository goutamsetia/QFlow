package com.qflow.notifications;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.qflow.database.DatabaseConfig;

public class NotificationDAO {

    // 1. ADD A NEW NOTIFICATION
    public void addNotification(String title, String message, String type) {

        String sql = "INSERT INTO AdminNotification "
                   + "(title, message, notification_type) "
                   + "VALUES (?, ?, ?)";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setString(1, title);
            pst.setString(2, message);
            pst.setString(3, type);

            pst.executeUpdate();

            System.out.println("Notification added successfully!");

        } catch (SQLException e) {

            System.out.println("Error adding notification: "
                    + e.getMessage());
        }
    }


    // 2. DISPLAY ALL NOTIFICATIONS
    public void displayNotifications() {

        String sql = "SELECT * FROM AdminNotification "
                   + "ORDER BY created_at DESC";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql);

            ResultSet rs = pst.executeQuery()
        ) {

            System.out.println("\n========== ADMIN NOTIFICATIONS ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int id = rs.getInt("notification_id");

                String title = rs.getString("title");

                String message = rs.getString("message");

                String type = rs.getString("notification_type");

                boolean isRead = rs.getBoolean("is_read");

                System.out.println("\nNotification ID: " + id);
                System.out.println("Title: " + title);
                System.out.println("Message: " + message);
                System.out.println("Type: " + type);

                System.out.println("Status: "
                        + (isRead ? "Read" : "Unread"));

                System.out.println("Created At: "
                        + rs.getTimestamp("created_at"));

                System.out.println("-----------------------------------------");
            }

            if (!found) {
                System.out.println("No notifications available.");
            }

        } catch (SQLException e) {

            System.out.println("Error displaying notifications: "
                    + e.getMessage());
        }
    }


    // 3. MARK NOTIFICATION AS READ
    public void markAsRead(int notificationId) {

        String sql = "UPDATE AdminNotification "
                   + "SET is_read = TRUE "
                   + "WHERE notification_id = ?";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setInt(1, notificationId);

            int rowsUpdated = pst.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("Notification marked as read!");
            } else {
                System.out.println("Notification ID not found.");
            }

        } catch (SQLException e) {

            System.out.println("Error updating notification: "
                    + e.getMessage());
        }
    }


    // 4. COUNT UNREAD NOTIFICATIONS
    public int getUnreadCount() {

        String sql = "SELECT COUNT(*) FROM AdminNotification "
                   + "WHERE is_read = FALSE";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql);

            ResultSet rs = pst.executeQuery()
        ) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {

            System.out.println("Error counting notifications: "
                    + e.getMessage());
        }

        return -1;
    }
}
