package com.qflow.service;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class ServiceMenu {

    public void showMenu(Scanner sc) {

        ServiceDAO dao = new ServiceDAO();

        int choice;

        do {

            TerminalUI.printHeader(TerminalUI.Theme.SERVICE, "SERVICE MANAGEMENT", "Configure offered services & average durations");
            TerminalUI.printMenuLead("What would you like to do?");

            TerminalUI.printMenuOption(1, "Add New Service");
            TerminalUI.printMenuOption(2, "View All Services");
            TerminalUI.printMenuOption(3, "Search Service By ID");
            TerminalUI.printMenuOption(4, "Update Service");
            TerminalUI.printMenuOption(5, "Delete Service");
            TerminalUI.printMenuOption(0, "Back to Main Menu");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-5): ");

            switch (choice) {

                case 1:
                    TerminalUI.printSection(TerminalUI.Theme.SERVICE, "ADD NEW SERVICE");

                    String name = TerminalUI.readLine(sc, "Enter service name: ");
                    String description = TerminalUI.readLine(sc, "Enter description: ");
                    int averageTime = TerminalUI.readInt(sc, "Enter average time (minutes): ");
                    String status = TerminalUI.readLine(sc, "Is this service active? (Y/N): ");

                    boolean isActive = status.equalsIgnoreCase("Y");

                    boolean added = dao.addService(name, description, averageTime, isActive);

                    if (added) {
                        TerminalUI.printSuccess("SERVICE ADDED SUCCESSFULLY!");
                    } else {
                        TerminalUI.printError("Service addition failed!");
                    }
                    break;

                case 2:
                    dao.getAllServices();
                    break;

                case 3:
                    int searchId = TerminalUI.readInt(sc, "Enter Service ID: ");
                    dao.getServiceById(searchId);
                    break;

                case 4:
                    TerminalUI.printSection(TerminalUI.Theme.SERVICE, "UPDATE SERVICE");

                    int updateId = TerminalUI.readInt(sc, "Enter Service ID to update: ");
                    boolean serviceExists = dao.getServiceById(updateId);

                    if (serviceExists) {
                        TerminalUI.printInfo("Enter new service details:");

                        String newName = TerminalUI.readLine(sc, "Enter new service name: ");
                        String newDescription = TerminalUI.readLine(sc, "Enter new description: ");
                        int newAverageTime = TerminalUI.readInt(sc, "Enter new average time (minutes): ");
                        String newStatus = TerminalUI.readLine(sc, "Should this service be active? (Y/N): ");

                        boolean newIsActive = newStatus.equalsIgnoreCase("Y");

                        boolean updated = dao.updateService(
                                updateId,
                                newName,
                                newDescription,
                                newAverageTime,
                                newIsActive
                        );

                        if (updated) {
                            TerminalUI.printSuccess("SERVICE UPDATED SUCCESSFULLY!");
                        } else {
                            TerminalUI.printError("Service update failed!");
                        }
                    }
                    break;

                case 5:
                    TerminalUI.printSection(TerminalUI.Theme.SERVICE, "DELETE SERVICE");

                    int deleteId = TerminalUI.readInt(sc, "Enter Service ID to delete: ");
                    boolean exists = dao.getServiceById(deleteId);

                    if (exists) {
                        String confirmation = TerminalUI.readLine(sc, "Are you sure you want to delete this service? (Y/N): ");

                        if (confirmation.equalsIgnoreCase("Y")) {
                            boolean deleted = dao.deleteService(deleteId);

                            if (deleted) {
                                TerminalUI.printSuccess("SERVICE DELETED SUCCESSFULLY!");
                            } else {
                                TerminalUI.printError("Service deletion failed. Please check the message above.");
                            }
                        } else if (confirmation.equalsIgnoreCase("N")) {
                            TerminalUI.printWarning("Service deletion cancelled.");
                        } else {
                            TerminalUI.printError("Invalid confirmation! Enter Y or N.");
                        }
                    }
                    break;

                case 0:
                    TerminalUI.printInfo("Returning to Main Menu...");
                    break;

                default:
                    TerminalUI.printError("Invalid choice! Please select between 0 and 5.");
            }

        } while (choice != 0);
    }
}
