
package com.qflow.service;

import com.qflow.database.DatabaseConfig;
import com.qflow.ui.TerminalUI;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ServiceDAO {

    // 1. ADD SERVICE
    public boolean addService(String name, String description,
                              int averageTime, boolean isActive) {

        String sql = "INSERT INTO Service "
                   + "(service_name, description, average_time, is_active) "
                   + "VALUES (?, ?, ?, ?)";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setString(1, name);
            pst.setString(2, description);
            pst.setInt(3, averageTime);
            pst.setBoolean(4, isActive);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // 2. VIEW ALL SERVICES
    public void getAllServices() {

        String sql = "SELECT * FROM Service";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql);
            ResultSet rs = pst.executeQuery()
        ) {

            TerminalUI.printSection(TerminalUI.Theme.SERVICE, "ALL SERVICES");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("service_id");
                TerminalUI.printCardHeader(TerminalUI.Theme.SERVICE, "SERVICE #" + id);
                TerminalUI.printField("Service ID", id);
                TerminalUI.printField("Service Name", rs.getString("service_name"));
                TerminalUI.printField("Description", rs.getString("description"));
                TerminalUI.printField("Average Time", rs.getInt("average_time") + " minutes");
                TerminalUI.printField("Status", TerminalUI.formatStatus(rs.getBoolean("is_active") ? "Active" : "Inactive"));
                TerminalUI.printCardFooter();
            }

            if (!found) {
                TerminalUI.printWarning("No services found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    // 3. SEARCH SERVICE BY ID
    public boolean getServiceById(int id) {

        String sql = "SELECT * FROM Service WHERE service_id = ?";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setInt(1, id);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                TerminalUI.printCardHeader(TerminalUI.Theme.SERVICE, "SERVICE DETAILS");
                TerminalUI.printField("Service ID", rs.getInt("service_id"));
                TerminalUI.printField("Service Name", rs.getString("service_name"));
                TerminalUI.printField("Description", rs.getString("description"));
                TerminalUI.printField("Average Time", rs.getInt("average_time") + " minutes");
                TerminalUI.printField("Status", TerminalUI.formatStatus(rs.getBoolean("is_active") ? "Active" : "Inactive"));
                TerminalUI.printCardFooter();

                return true;

            } else {

                TerminalUI.printWarning("Service Not Found!");
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // 4. UPDATE SERVICE
    public boolean updateService(int id, String name,
                                 String description, int averageTime,
                                 boolean isActive) {

        String sql = "UPDATE Service SET service_name = ?, "
                   + "description = ?, average_time = ?, "
                   + "is_active = ? WHERE service_id = ?";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setString(1, name);
            pst.setString(2, description);
            pst.setInt(3, averageTime);
            pst.setBoolean(4, isActive);
            pst.setInt(5, id);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // 5. DELETE SERVICE
    public boolean deleteService(int id) {

        String sql = "DELETE FROM Service WHERE service_id = ?";

        try (
            Connection con = DriverManager.getConnection(
                DatabaseConfig.URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD
            );

            PreparedStatement pst = con.prepareStatement(sql)
        ) {

            pst.setInt(1, id);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {

            if (e.getErrorCode() == 1451) {
                TerminalUI.printError("Service cannot be deleted! This service is linked to existing records.");
            } else {
                e.printStackTrace();
            }

            return false;
        }
    }
}
