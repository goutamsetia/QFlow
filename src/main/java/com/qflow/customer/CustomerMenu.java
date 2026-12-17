package com.qflow.customer;

import java.util.Scanner;
import com.qflow.ui.TerminalUI;

public class CustomerMenu {

    public void showMenu(Scanner sc) {

        CustomerDAO dao = new CustomerDAO();

        int choice;

        do {

            TerminalUI.printHeader(TerminalUI.Theme.CUSTOMER, "CUSTOMER MANAGEMENT", "Manage customer profiles & CSV imports");
            TerminalUI.printMenuLead("What would you like to do?");

            TerminalUI.printMenuOption(1, "Add New Customer");
            TerminalUI.printMenuOption(2, "View All Customers");
            TerminalUI.printMenuOption(3, "Search Customer By ID");
            TerminalUI.printMenuOption(4, "Update Customer Details");
            TerminalUI.printMenuOption(5, "Delete Customer");
            TerminalUI.printMenuOption(6, "Import Customers from CSV");
            TerminalUI.printMenuOption(0, "Back to Main Menu");

            TerminalUI.printMenuDivider();

            choice = TerminalUI.readInt(sc, "Enter your choice (0-6): ");

            switch (choice) {

                case 1:
                    TerminalUI.printSection(TerminalUI.Theme.CUSTOMER, "ADD NEW CUSTOMER");

                    String name = TerminalUI.readLine(sc, "Enter customer name: ");
                    String phone = TerminalUI.readLine(sc, "Enter phone number: ");
                    String email = TerminalUI.readLine(sc, "Enter email: ");

                    boolean result = dao.addCustomer(name, phone, email);

                    if (result) {
                        TerminalUI.printSuccess("Customer Added Successfully!");
                    } else {
                        TerminalUI.printError("Customer Addition Failed!");
                    }
                    break;

                case 2:
                    TerminalUI.printSection(TerminalUI.Theme.CUSTOMER, "ALL CUSTOMERS");
                    dao.getAllCustomers();
                    break;

                case 3:
                    int id = TerminalUI.readInt(sc, "Enter Customer ID: ");
                    dao.getCustomerById(id);
                    break;

                case 4:
                    TerminalUI.printSection(TerminalUI.Theme.CUSTOMER, "UPDATE CUSTOMER");

                    int updateId = TerminalUI.readInt(sc, "Enter Customer ID to update: ");

                    TerminalUI.printInfo("Enter the new customer details:");

                    String newName = TerminalUI.readLine(sc, "Enter new name: ");
                    String newPhone = TerminalUI.readLine(sc, "Enter new phone number: ");
                    String newEmail = TerminalUI.readLine(sc, "Enter new email: ");

                    boolean updated = dao.updateCustomer(updateId, newName, newPhone, newEmail);

                    if (updated) {
                        TerminalUI.printSuccess("CUSTOMER UPDATED SUCCESSFULLY!");
                    } else {
                        TerminalUI.printError("Customer update failed! Please check the Customer ID and try again.");
                    }
                    break;

                case 5:
                    TerminalUI.printSection(TerminalUI.Theme.CUSTOMER, "DELETE CUSTOMER");

                    int deleteId = TerminalUI.readInt(sc, "Enter Customer ID to delete: ");

                    boolean exists = dao.getCustomerById(deleteId);

                    if (exists) {
                        String confirmation = TerminalUI.readLine(sc, "Are you sure you want to delete this customer? (Y/N): ");

                        if (confirmation.equalsIgnoreCase("Y")) {
                            boolean deleted = dao.deleteCustomer(deleteId);

                            if (deleted) {
                                TerminalUI.printSuccess("CUSTOMER DELETED SUCCESSFULLY!");
                            } else {
                                TerminalUI.printError("Deletion could not be completed. Please check the message above.");
                            }
                        } else if (confirmation.equalsIgnoreCase("N")) {
                            TerminalUI.printWarning("Customer deletion cancelled.");
                        } else {
                            TerminalUI.printError("Invalid confirmation! Please enter Y or N.");
                        }
                    }
                    break;

                case 6:
                    TerminalUI.printSection(TerminalUI.Theme.CUSTOMER, "IMPORT CUSTOMERS FROM CSV");

                    String filePath = TerminalUI.readLine(sc, "Enter CSV file path: ");
                    TerminalUI.showSpinner("Importing customer records", 280);
                    dao.importCustomersFromCSV(filePath);
                    break;

                case 0:
                    TerminalUI.printInfo("Returning to Main Menu...");
                    break;

                default:
                    TerminalUI.printError("Invalid choice! Please select between 0 and 6.");
            }

        } while (choice != 0);
    }
}
