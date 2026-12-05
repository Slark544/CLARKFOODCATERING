
package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.DatabaseConnection;
import com.scc.dao.UserDao;
import com.scc.model.Role;
import com.scc.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class StaffMenu {

    private final Scanner scanner = new Scanner(System.in);
    private final User user;

    private final UserDao userDao = new UserDao();
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public StaffMenu(User user) {
        this.user = user;
    }

    public void run() {
        showMenu();
    }

    public void showMenu() {

        if (user == null || user.role() != Role.STAFF) {
            System.out.println("Access denied. Staff account required.");
            return;
        }

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("          STAFF DASHBOARD");
            System.out.println("==================================");
            System.out.println("Welcome, " + user.username());
            System.out.println("----------------------------------");
            System.out.println("1. Manage Customers");
            System.out.println("2. View My Profile");
            System.out.println("3. Logout");
            System.out.println("==================================");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> customerMenu();

                case 2 -> viewProfile();

                case 3 -> {
                    System.out.println("Logging out...");
                    running = false;
                }

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // =========================================
    // CUSTOMER MANAGEMENT MENU
    // =========================================

    private void customerMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("       CUSTOMER MANAGEMENT");
            System.out.println("==================================");
            System.out.println("1. Add Customer");
            System.out.println("2. View Customers");
            System.out.println("3. Update Customer");
            System.out.println("4. Delete Customer");
            System.out.println("5. Back");
            System.out.println("==================================");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> addCustomer();

                case 2 -> viewCustomers();

                case 3 -> updateCustomer();

                case 4 -> deleteCustomer();

                case 5 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // =========================================
    // CREATE CUSTOMER
    // =========================================

    private void addCustomer() {

        System.out.println("\n========== ADD CUSTOMER ==========");

        String username = readText("Enter username: ");
        String password = readText("Enter password: ");

        if (userDao.usernameExists(username)) {
            System.out.println("Username already exists.");
            return;
        }

        boolean success = userDao.createUser(
                username,
                password,
                Role.CUSTOMER
        );

        if (success) {
            System.out.println("Customer successfully added.");

            activityLogDao.logAction(
                    user.id(),
                    "CREATE CUSTOMER",
                    "Staff added customer: " + username
            );

        } else {
            System.out.println("Failed to add customer.");
        }
    }

    // =========================================
    // READ CUSTOMERS
    // =========================================

    private void viewCustomers() {

        System.out.println("\n========== CUSTOMER LIST ==========");

        List<User> customers = userDao.getUsersByRole(Role.CUSTOMER);

        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }

        System.out.printf(
                "%-8s %-20s %-15s%n",
                "ID", "USERNAME", "STATUS"
        );

        System.out.println("------------------------------------------");

        for (User customer : customers) {

            System.out.printf(
                    "%-8d %-20s %-15s%n",
                    customer.id(),
                    customer.username(),
                    customer.status()
            );
        }

        System.out.println("------------------------------------------");
        System.out.println("Total Customers: " + customers.size());
    }

    // =========================================
    // UPDATE CUSTOMER
    // =========================================

    private void updateCustomer() {

        System.out.println("\n========== UPDATE CUSTOMER ==========");

        viewCustomers();

        int customerId = readInt("Enter customer ID: ");

        String username = readText("Enter new username: ");
        String password = readText("Enter new password: ");

        String checkSql = """
                SELECT id
                FROM users
                WHERE id = ?
                AND roles = 'CUSTOMER'
                """;

        String updateSql = """
                UPDATE users
                SET username = ?, password = ?
                WHERE id = ?
                AND roles = 'CUSTOMER'
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {

                check.setInt(1, customerId);

                try (ResultSet rs = check.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Customer not found.");
                        return;
                    }
                }
            }

            if (userDao.usernameExists(username)) {

                // Allow the existing username of this same customer.
                try (PreparedStatement check = conn.prepareStatement(
                        "SELECT id FROM users WHERE username = ?")) {

                    check.setString(1, username);

                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next() && rs.getInt("id") != customerId) {
                            System.out.println("Username already exists.");
                            return;
                        }
                    }
                }
            }

            try (PreparedStatement update = conn.prepareStatement(updateSql)) {

                update.setString(1, username);
                update.setString(2, password);
                update.setInt(3, customerId);

                if (update.executeUpdate() > 0) {

                    System.out.println("Customer updated successfully.");

                    activityLogDao.logAction(
                            user.id(),
                            "UPDATE CUSTOMER",
                            "Staff updated customer ID: " + customerId
                    );

                } else {
                    System.out.println("Unable to update customer.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Update error: " + e.getMessage());
        }
    }

    // =========================================
    // DELETE CUSTOMER
    // =========================================

    private void deleteCustomer() {

        System.out.println("\n========== DELETE CUSTOMER ==========");

        viewCustomers();

        int customerId = readInt("Enter customer ID to delete: ");

        String confirm = readText(
                "Are you sure you want to delete this customer? (Y/N): "
        );

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        String sql = """
                DELETE FROM users
                WHERE id = ?
                AND roles = 'CUSTOMER'
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            if (pstmt.executeUpdate() > 0) {

                System.out.println("Customer deleted successfully.");

                activityLogDao.logAction(
                        user.id(),
                        "DELETE CUSTOMER",
                        "Staff deleted customer ID: " + customerId
                );

            } else {
                System.out.println("Customer not found.");
            }

        } catch (SQLException e) {
            System.out.println("Delete error: " + e.getMessage());
        }
    }

    // =========================================
    // VIEW STAFF PROFILE
    // =========================================

    private void viewProfile() {

        System.out.println("\n========== MY PROFILE ==========");
        System.out.println("ID       : " + user.id());
        System.out.println("Username : " + user.username());
        System.out.println("Role     : " + user.role());
        System.out.println("Status   : " + user.status());
    }

    // =========================================
    // INPUT HELPERS
    // =========================================

    private String readText(String message) {

        while (true) {

            System.out.print(message);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("Input cannot be empty.");
        }
    }

    private int readInt(String message) {

        while (true) {

            System.out.print(message);
            String value = scanner.nextLine().trim();

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}