
package com.qflow.notifications;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.qflow.database.DatabaseConfig;

public class NotificationMonitor {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private final NotificationDAO dao = new NotificationDAO();

    // Check every minute
    public void startMonitoring() {

        scheduler.scheduleAtFixedRate(() -> {
            checkWaitingTokens();
            checkInactiveCounters();
        }, 0, 1, TimeUnit.MINUTES);

        System.out.println("Notification monitoring started!");
    }

    // FEATURE 1: QUEUE OVERLOAD ALERT
    private void checkWaitingTokens() {

        String sql =
                "SELECT COUNT(*) FROM Token WHERE status = 'WAITING'";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                int waitingCount = rs.getInt(1);

                if (waitingCount > 10 &&
                        !recentNotificationExists(
                                "Queue Overload Alert")) {

                    dao.addNotification(
                            "Queue Overload Alert",
                            waitingCount +
                            " tokens are currently waiting. Please manage the queue.",
                            "WARNING"
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Queue monitoring error: "
                    + e.getMessage());
        }
    }

    // FEATURE 2: INACTIVE COUNTER ALERT
    private void checkInactiveCounters() {

        String sql =
                "SELECT COUNT(*) FROM Counter WHERE is_active = 0";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                int inactiveCount = rs.getInt(1);

                if (inactiveCount > 0 &&
                        !recentNotificationExists(
                                "Inactive Counter Alert")) {

                    dao.addNotification(
                            "Inactive Counter Alert",
                            inactiveCount +
                            " counter(s) are currently inactive.",
                            "ALERT"
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Counter monitoring error: "
                    + e.getMessage());
        }
    }

    // PREVENT DUPLICATE NOTIFICATIONS
    private boolean recentNotificationExists(String title) {

        String sql =
                "SELECT COUNT(*) FROM AdminNotification "
              + "WHERE title = ? "
              + "AND created_at >= NOW() - INTERVAL 30 MINUTE";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, title);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.out.println("Duplicate check error: "
                    + e.getMessage());
        }

        // Do not create an alert if duplicate checking fails.
        return true;
    }

    // STOP MONITORING
    public void stopMonitoring() {
        scheduler.shutdown();
        System.out.println("Notification monitoring stopped.");
    }
}
