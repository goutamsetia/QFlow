package com.qflow.notifications;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.qflow.database.DatabaseConfig;
import com.qflow.ui.TerminalUI;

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

            TerminalUI.printSuccess("Notification added successfully!");

        } catch (SQLException e) {

            TerminalUI.printError("Error adding notification: " + e.getMessage());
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

            TerminalUI.printSection(TerminalUI.Theme.NOTIFICATIONS, "ADMIN NOTIFICATIONS");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int id = rs.getInt("notification_id");
                String title = rs.getString("title");
                String message = rs.getString("message");
                String type = rs.getString("notification_type");
                boolean isRead = rs.getBoolean("is_read");

                TerminalUI.printCardHeader(TerminalUI.Theme.NOTIFICATIONS, "NOTIFICATION #" + id);
                TerminalUI.printField("Notification ID", id);
                TerminalUI.printField("Title", title);
                TerminalUI.printField("Message", message);
                TerminalUI.printField("Type", TerminalUI.formatStatus(type));
                TerminalUI.printField("Status", TerminalUI.formatStatus(isRead ? "Read" : "Unread"));
                TerminalUI.printField("Created At", rs.getTimestamp("created_at"));
                TerminalUI.printCardFooter();
            }

            if (!found) {
                TerminalUI.printInfo("No notifications available.");
            }

        } catch (SQLException e) {

            TerminalUI.printError("Error displaying notifications: " + e.getMessage());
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
                TerminalUI.printSuccess("Notification marked as read!");
            } else {
                TerminalUI.printWarning("Notification ID not found.");
            }

        } catch (SQLException e) {

            TerminalUI.printError("Error updating notification: " + e.getMessage());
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

            TerminalUI.printError("Error counting notifications: " + e.getMessage());
        }

        return -1;
    }
}
