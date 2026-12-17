package com.qflow.reports;

import com.qflow.database.DatabaseConfig;
import com.qflow.notifications.NotificationDAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Comparator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;//ExecutorService is the manager of background tasks.It controls worker threads and gives them work.
import java.util.concurrent.Executors;//Executors is a utility class used to create ExecutorService objects.
import java.util.concurrent.Future;//A Future represents a task that was given to the executor but may still be running.
import com.qflow.ui.TerminalUI;

public class ReportsDAO {

    // 1. TOKEN SUMMARY REPORT
    public void getTokenSummary() {

        String sql =
                "SELECT COUNT(*) AS total_tokens, "
              + "SUM(CASE WHEN status = 'WAITING' THEN 1 ELSE 0 END) AS waiting, "
              + "SUM(CASE WHEN status = 'SERVING' THEN 1 ELSE 0 END) AS serving, "
              + "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed, "
              + "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled "
              + "FROM Token";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);

             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "TOKEN SUMMARY REPORT");
                TerminalUI.printField("Total Tokens", rs.getInt("total_tokens"));
                TerminalUI.printField("Waiting Tokens", TerminalUI.AMBER + rs.getInt("waiting") + TerminalUI.RESET);
                TerminalUI.printField("Serving Tokens", TerminalUI.CYAN + rs.getInt("serving") + TerminalUI.RESET);
                TerminalUI.printField("Completed Tokens", TerminalUI.EMERALD + rs.getInt("completed") + TerminalUI.RESET);
                TerminalUI.printField("Cancelled Tokens", TerminalUI.CORAL + rs.getInt("cancelled") + TerminalUI.RESET);
                TerminalUI.printCardFooter();
            }

        } catch (SQLException e) {
            TerminalUI.printError("Error generating report: " + e.getMessage());
        }
    }


    // 2. SERVICE-WISE TOKEN REPORT
    public void getServiceWiseReport() {

        String sql =
                "SELECT s.service_name, "
              + "COUNT(t.token_id) AS total_tokens, "
              + "SUM(CASE WHEN t.status = 'WAITING' THEN 1 ELSE 0 END) AS waiting, "
              + "SUM(CASE WHEN t.status = 'SERVING' THEN 1 ELSE 0 END) AS serving, "
              + "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed, "
              + "SUM(CASE WHEN t.status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled "
              + "FROM Service s "
              + "LEFT JOIN Token t ON s.service_id = t.service_id "
              + "GROUP BY s.service_id, s.service_name "
              + "ORDER BY s.service_id";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);

             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "SERVICE-WISE TOKEN REPORT");

            List<String> serviceRecords = new ArrayList<>();
            boolean hasRecords = false;
            while (rs.next()) {
                if (rs.getInt("total_tokens") > 0) {
                    hasRecords = true;
                }
                String record =
                        rs.getString("service_name") + " | "
                      + rs.getInt("total_tokens") + " | "
                      + rs.getInt("waiting") + " | "
                      + rs.getInt("serving") + " | "
                      + rs.getInt("completed") + " | "
                      + rs.getInt("cancelled");

                serviceRecords.add(record);
            }
            if (!hasRecords) {
                TerminalUI.printRawLine(TerminalUI.AMBER + "No service records with tokens found." + TerminalUI.RESET);
                TerminalUI.printCardFooter();
                return;
            }
            TerminalUI.printRawLine(TerminalUI.SLATE + "Service | Total | Wait | Serve | Done | Cancel" + TerminalUI.RESET);
            TerminalUI.printCardSeparator();
            serviceRecords.stream()

                    // filter(): Keep services having at least one token
                    .filter(record ->
                            Integer.parseInt(record.split(" \\| ")[1]) > 0)

                    // distinct(): Remove duplicate records
                    .distinct()

                    // sorted(): Highest token count first
                    .sorted(Comparator.comparingInt(
                            (String record) ->
                            Integer.parseInt(record.split(" \\| ")[1])
                    ).reversed())

                    // skip(): Skip zero records
                    .skip(0)

                    // limit(): Display at most 5 services
                    .limit(5)

                    // forEach(): Display records
                   .forEach(record -> TerminalUI.printRawLine(TerminalUI.WHITE + record + TerminalUI.RESET));

            TerminalUI.printCardFooter();

        } catch (SQLException e) {
            TerminalUI.printError("Error generating service-wise report: " + e.getMessage());
        }
    }


    // 3. DAILY TOKEN REPORT
    public void getDailyTokenReport() {

        String sql =
                "SELECT COUNT(*) AS total_tokens, "
              + "SUM(CASE WHEN status = 'WAITING' THEN 1 ELSE 0 END) AS waiting, "
              + "SUM(CASE WHEN status = 'SERVING' THEN 1 ELSE 0 END) AS serving, "
              + "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed, "
              + "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled "
              + "FROM Token "
              + "WHERE issue_date = CURDATE()";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);

             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "DAILY TOKEN REPORT");
                TerminalUI.printField("Date", java.time.LocalDate.now());
                TerminalUI.printField("Total Tokens", rs.getInt("total_tokens"));
                TerminalUI.printField("Waiting Tokens", TerminalUI.AMBER + rs.getInt("waiting") + TerminalUI.RESET);
                TerminalUI.printField("Serving Tokens", TerminalUI.CYAN + rs.getInt("serving") + TerminalUI.RESET);
                TerminalUI.printField("Completed Tokens", TerminalUI.EMERALD + rs.getInt("completed") + TerminalUI.RESET);
                TerminalUI.printField("Cancelled Tokens", TerminalUI.CORAL + rs.getInt("cancelled") + TerminalUI.RESET);
                TerminalUI.printCardFooter();
            }

        } catch (SQLException e) {
            TerminalUI.printError("Error generating daily report: " + e.getMessage());
        }
    }


    // 4. AVERAGE SERVICE TIME REPORT
    public void getAverageServiceTime() {

        String sql =
                "SELECT AVG(TIMESTAMPDIFF(MINUTE, "
              + "created_at, completed_at)) AS average_time "
              + "FROM Token "
              + "WHERE status = 'COMPLETED' "
              + "AND completed_at IS NOT NULL";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);

             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {

                double averageTime = rs.getDouble("average_time");

                TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "AVERAGE SERVICE TIME REPORT");

                if (rs.wasNull()) {
                    TerminalUI.printRawLine(TerminalUI.AMBER + "No completed tokens available." + TerminalUI.RESET);
                } else {
                    TerminalUI.printField("Average Service Time", String.format("%.2f minutes", averageTime));
                }

                TerminalUI.printCardFooter();
            }

        } catch (SQLException e) {
            TerminalUI.printError("Error generating average service time report: " + e.getMessage());
        }
    }


    // 5. PRIORITY-WISE TOKEN REPORT
    public void getPriorityWiseReport() {

        String sql =
                "SELECT priority, "
              + "COUNT(*) AS total_tokens, "
              + "SUM(CASE WHEN status = 'WAITING' THEN 1 ELSE 0 END) AS waiting, "
              + "SUM(CASE WHEN status = 'SERVING' THEN 1 ELSE 0 END) AS serving, "
              + "SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed, "
              + "SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled "
              + "FROM Token "
              + "GROUP BY priority "
              + "ORDER BY CASE priority "
              + "WHEN 'EMERGENCY' THEN 1 "
              + "WHEN 'SENIOR' THEN 2 "
              + "WHEN 'NORMAL' THEN 3 "
              + "END";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);

             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            TerminalUI.printSection(TerminalUI.Theme.REPORTS, "PRIORITY-WISE TOKEN REPORT");

            boolean found = false;
            while (rs.next()) {
                found = true;
                String priority = rs.getString("priority");
                TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "PRIORITY: " + priority);
                TerminalUI.printField("Priority", TerminalUI.formatPriority(priority));
                TerminalUI.printField("Total Tokens", rs.getInt("total_tokens"));
                TerminalUI.printField("Waiting Tokens", TerminalUI.AMBER + rs.getInt("waiting") + TerminalUI.RESET);
                TerminalUI.printField("Serving Tokens", TerminalUI.CYAN + rs.getInt("serving") + TerminalUI.RESET);
                TerminalUI.printField("Completed Tokens", TerminalUI.EMERALD + rs.getInt("completed") + TerminalUI.RESET);
                TerminalUI.printField("Cancelled Tokens", TerminalUI.CORAL + rs.getInt("cancelled") + TerminalUI.RESET);
                TerminalUI.printCardFooter();
            }

            if (!found) {
                TerminalUI.printWarning("No token priority data available.");
            }

        } catch (SQLException e) {
            TerminalUI.printError("Error generating priority-wise report: " + e.getMessage());
        }
    }


    // 6. COUNTER PERFORMANCE REPORT
    public void getCounterPerformanceReport() {

        String sql =
                "SELECT c.counter_name, "
              + "COUNT(t.token_id) AS total_tokens, "
              + "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed, "
              + "SUM(CASE WHEN t.status = 'SERVING' THEN 1 ELSE 0 END) AS serving "
              + "FROM Counter c "
              + "LEFT JOIN Token t ON c.counter_id = t.counter_id "
              + "GROUP BY c.counter_id, c.counter_name "
              + "ORDER BY c.counter_id";

        try (Connection con = DriverManager.getConnection(
                    DatabaseConfig.URL,
                    DatabaseConfig.USERNAME,
                    DatabaseConfig.PASSWORD);

             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            TerminalUI.printSection(TerminalUI.Theme.REPORTS, "COUNTER PERFORMANCE REPORT");

            boolean found = false;
            while (rs.next()) {
                found = true;
                String counterName = rs.getString("counter_name");
                TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "COUNTER: " + counterName);
                TerminalUI.printField("Counter Name", counterName);
                TerminalUI.printField("Total Tokens", rs.getInt("total_tokens"));
                TerminalUI.printField("Completed Tokens", TerminalUI.EMERALD + rs.getInt("completed") + TerminalUI.RESET);
                TerminalUI.printField("Serving Tokens", TerminalUI.CYAN + rs.getInt("serving") + TerminalUI.RESET);
                TerminalUI.printCardFooter();
            }

            if (!found) {
                TerminalUI.printWarning("No counter performance records found.");
            }

        } catch (SQLException e) {
            TerminalUI.printError("Error generating counter performance report: " + e.getMessage());
        }
    }

    
// 7. GENERATE REPORTS USING MULTITHREADING
public void generateAllReportsParallel() {

    TerminalUI.printSection(TerminalUI.Theme.REPORTS, "BACKGROUND REPORT GENERATION");

    // Create a thread pool containing 3 worker threads
    ExecutorService executor = Executors.newFixedThreadPool(3);

    // Submit Token Summary Report
    Future<?> report1 = executor.submit(() -> {
        TerminalUI.printInfo("[Thread 1] Generating Token Summary...");
        getTokenSummary();
        TerminalUI.printSuccess("[Thread 1] Token Summary task finished.");
    });

    // Submit Service-wise Report
    Future<?> report2 = executor.submit(() -> {
        TerminalUI.printInfo("[Thread 2] Generating Service-wise Report...");
        getServiceWiseReport();
        TerminalUI.printSuccess("[Thread 2] Service-wise Report task finished.");
    });

    // Submit Counter Performance Report
    Future<?> report3 = executor.submit(() -> {
        TerminalUI.printInfo("[Thread 3] Generating Counter Performance...");
        getCounterPerformanceReport();
        TerminalUI.printSuccess("[Thread 3] Counter Performance task finished.");
    });

    // Stop accepting new tasks
    // Already submitted tasks will continue running
    executor.shutdown();

    // Create a separate thread to monitor report completion
    Runnable monitorTask = () -> {

        try {

            // Wait for all three reports to finish
            report1.get();
            report2.get();
            report3.get();
            NotificationDAO notificationDAO = new NotificationDAO();

notificationDAO.addNotification(
        "Daily Reports Completed",
        "All background report tasks have finished.",
        "SUCCESS"
);

            TerminalUI.printCardHeader(TerminalUI.Theme.REPORTS, "REPORT GENERATION STATUS");
            TerminalUI.printField("Token Summary", TerminalUI.formatStatus("SUCCESS"));
            TerminalUI.printField("Service-wise Report", TerminalUI.formatStatus("SUCCESS"));
            TerminalUI.printField("Counter Performance", TerminalUI.formatStatus("SUCCESS"));
            TerminalUI.printCardFooter();

            TerminalUI.printSuccess("All background report tasks have finished!");

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            TerminalUI.printWarning("Report monitoring was interrupted.");

        } catch (ExecutionException e) {

            TerminalUI.printError("Error in report task: " + e.getCause());

        }
    };

    // Start the monitoring thread
    Thread monitorThread = new Thread(monitorTask);
    monitorThread.start();

    // Main application does not wait for reports
    TerminalUI.printInfo("Reports started in the background! You can continue using the application.");
}

}
