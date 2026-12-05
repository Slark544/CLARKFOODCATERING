
package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.dao.CateringDao;
import com.scc.model.User;
import com.scc.model.Role;

import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final Scanner scanner;
    private final UserDao userDao;
    private final CateringDao cateringDao;
    private final User admin;

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public AdminMenu(
            Scanner scanner,
            UserDao userDao,
            CateringDao cateringDao,
            User admin) {

        this.scanner = scanner;
        this.userDao = userDao;
        this.cateringDao = cateringDao;
        this.admin = admin;
    }

    // =========================================
    // MAIN ADMIN MENU
    // =========================================

    public void showMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("          ADMIN DASHBOARD");
            System.out.println("==================================");
            System.out.println("Welcome, " + admin.username());
            System.out.println("----------------------------------");
            System.out.println("1. Manage Users");
            System.out.println("2. Manage Food Menu");
            System.out.println("3. Manage Catering Packages");
            System.out.println("4. Manage Orders");
            System.out.println("5. Manage Reservations");
            System.out.println("6. View Payments");
            System.out.println("7. Manage Inventory");
            System.out.println("8. Sales Reports");
            System.out.println("9. My Profile");
            System.out.println("10. Logout");
            System.out.println("==================================");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> manageUsers();

                case 2 -> manageFoods();

                case 3 -> managePackages();

                case 4 -> manageOrders();

                case 5 -> manageReservations();

                case 6 -> cateringDao.viewPayments();

                case 7 -> manageInventory();

                case 8 -> cateringDao.salesReport();

                case 9 -> viewProfile();

                case 10 -> {
                    System.out.println("Admin logging out...");
                    running = false;
                }

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // Allows compatibility if another class calls run().
    public void run() {
        showMenu();
    }

    // =========================================
    // USER MANAGEMENT
    // =========================================

    private void manageUsers() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== USER MANAGEMENT ==========");
            System.out.println("1. Add User");
            System.out.println("2. View All Users");
            System.out.println("3. Update User Role/Status");
            System.out.println("4. Delete User");
            System.out.println("5. View Pending Accounts");
            System.out.println("6. Approve Account");
            System.out.println("7. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> addUser();

                case 2 -> viewUsers();

                case 3 -> updateUser();

                case 4 -> deleteUser();

                case 5 -> viewPendingUsers();

                case 6 -> approveUser();

                case 7 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // CREATE USER

    private void addUser() {

        System.out.println("\n========== ADD USER ==========");

        String username = readText("Enter username: ");

        if (userDao.usernameExists(username)) {
            System.out.println("Username already exists.");
            return;
        }

        String password = readText("Enter password: ");

        System.out.println("\nAvailable Roles:");
        System.out.println("1. ADMIN");
        System.out.println("2. STAFF");
        System.out.println("3. CUSTOMER");

        int roleChoice = readInt("Select role: ");

        Role role;

        switch (roleChoice) {

            case 1 -> role = Role.ADMIN;

            case 2 -> role = Role.STAFF;

            case 3 -> role = Role.CUSTOMER;

            default -> {
                System.out.println("Invalid role.");
                return;
            }
        }

        boolean success = userDao.createUser(
                username,
                password,
                role
        );

        if (success) {
            System.out.println("User created successfully.");
        } else {
            System.out.println("Failed to create user.");
        }
    }

    // READ USERS

    private void viewUsers() {

        System.out.println("\n========== ALL USERS ==========");

        List<User> users = userDao.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        System.out.printf(
                "%-8s %-20s %-15s %-15s%n",
                "ID", "USERNAME", "ROLE", "STATUS"
        );

        System.out.println("----------------------------------------------");

        for (User user : users) {

            System.out.printf(
                    "%-8d %-20s %-15s %-15s%n",
                    user.id(),
                    user.username(),
                    user.role(),
                    user.status()
            );
        }
    }

    // UPDATE USER

    private void updateUser() {

        System.out.println("\n========== UPDATE USER ==========");

        viewUsers();

        int userId = readInt("Enter user ID: ");

        if (userId == admin.id()) {
            System.out.println("You cannot modify your own role/status here.");
            return;
        }

        if (userDao.getUserById(userId).isEmpty()) {
            System.out.println("User not found.");
            return;
        }

        System.out.println("\nAvailable Roles:");
        System.out.println("ADMIN");
        System.out.println("STAFF");
        System.out.println("CUSTOMER");

        String role = readText("Enter new role: ").toUpperCase();

        System.out.println("\nAvailable Status:");
        System.out.println("APPROVED");
        System.out.println("PENDING");

        String status = readText("Enter new status: ").toUpperCase();

        boolean success = userDao.updateUserRoleAndStatus(
                userId,
                role,
                status
        );

        if (success) {
            System.out.println("User updated successfully.");
        } else {
            System.out.println("Failed to update user.");
        }
    }

    // DELETE USER

    private void deleteUser() {

        System.out.println("\n========== DELETE USER ==========");

        viewUsers();

        int userId = readInt("Enter user ID to delete: ");

        if (userId == admin.id()) {
            System.out.println("You cannot delete your own account.");
            return;
        }

        if (userDao.getUserById(userId).isEmpty()) {
            System.out.println("User not found.");
            return;
        }

        String confirm = readText(
                "Confirm deletion? (Y/N): "
        );

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean success = userDao.deleteUser(userId);

        if (success) {
            System.out.println("User deleted successfully.");
        } else {
            System.out.println("Failed to delete user.");
        }
    }

    // VIEW PENDING USERS

    private void viewPendingUsers() {

        System.out.println("\n========== PENDING ACCOUNTS ==========");

        List<User> users = userDao.getPendingUsers();

        if (users.isEmpty()) {
            System.out.println("No pending accounts.");
            return;
        }

        for (User user : users) {

            System.out.println(
                    "ID: " + user.id()
                            + " | Username: " + user.username()
                            + " | Role: " + user.role()
                            + " | Status: " + user.status()
            );
        }
    }

    // APPROVE USER

    private void approveUser() {

        viewPendingUsers();

        int userId = readInt("Enter user ID to approve: ");

        boolean success = userDao.approveUser(userId);

        if (success) {
            System.out.println("Account approved successfully.");
        } else {
            System.out.println("Unable to approve account.");
        }
    }

    // =========================================
    // FOOD MANAGEMENT
    // =========================================

    private void manageFoods() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== FOOD MANAGEMENT ==========");
            System.out.println("1. Add Food");
            System.out.println("2. View Foods");
            System.out.println("3. Delete Food");
            System.out.println("4. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> addFood();

                case 2 -> cateringDao.viewFoods();

                case 3 -> deleteFood();

                case 4 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addFood() {

        System.out.println("\n========== ADD FOOD ==========");

        String name = readText("Food name: ");
        String description = readText("Description: ");
        String category = readText("Category: ");
        double price = readDouble("Price: ");

        if (price <= 0) {
            System.out.println("Price must be greater than zero.");
            return;
        }

        boolean success = cateringDao.addFood(
                name,
                description,
                category,
                price
        );

        System.out.println(
                success ? "Food added successfully."
                        : "Failed to add food."
        );
    }

    private void deleteFood() {

        cateringDao.viewFoods();

        int id = readInt("Enter food ID to delete: ");

        String confirm = readText("Confirm deletion? (Y/N): ");

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean success = cateringDao.deleteFood(id);

        System.out.println(
                success ? "Food deleted successfully."
                        : "Failed to delete food."
        );
    }

    // =========================================
    // CATERING PACKAGE MANAGEMENT
    // =========================================

    private void managePackages() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== PACKAGE MANAGEMENT ==========");
            System.out.println("1. Add Package");
            System.out.println("2. View Packages");
            System.out.println("3. Delete Package");
            System.out.println("4. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> addPackage();

                case 2 -> cateringDao.viewPackages();

                case 3 -> deletePackage();

                case 4 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addPackage() {

        System.out.println("\n========== ADD PACKAGE ==========");

        String name = readText("Package name: ");
        String description = readText("Description: ");
        double price = readDouble("Price: ");
        int guestLimit = readInt("Guest limit: ");

        if (price <= 0 || guestLimit <= 0) {
            System.out.println("Invalid package details.");
            return;
        }

        boolean success = cateringDao.addPackage(
                name,
                description,
                price,
                guestLimit
        );

        System.out.println(
                success ? "Package added successfully."
                        : "Failed to add package."
        );
    }

    private void deletePackage() {

        cateringDao.viewPackages();

        int id = readInt("Enter package ID: ");

        String confirm = readText("Confirm deletion? (Y/N): ");

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Deletion cancelled.");
            return;
        }

        boolean success = cateringDao.deletePackage(id);

        System.out.println(
                success ? "Package deleted successfully."
                        : "Failed to delete package."
        );
    }

    // =========================================
    // ORDER MANAGEMENT
    // =========================================

    private void manageOrders() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== ORDER MANAGEMENT ==========");
            System.out.println("1. View Orders");
            System.out.println("2. Update Order Status");
            System.out.println("3. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> cateringDao.viewOrders();

                case 2 -> updateOrderStatus();

                case 3 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void updateOrderStatus() {

        cateringDao.viewOrders();

        int id = readInt("Enter order ID: ");

        System.out.println(
                "Statuses: PENDING, CONFIRMED, PREPARING, READY, COMPLETED, CANCELLED"
        );

        String status = readText("Enter new status: ").toUpperCase();

        boolean success = cateringDao.updateOrderStatus(id, status);

        System.out.println(
                success ? "Order status updated."
                        : "Failed to update order status."
        );
    }

    // =========================================
    // RESERVATION MANAGEMENT
    // =========================================

    private void manageReservations() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== RESERVATION MANAGEMENT ==========");
            System.out.println("1. View Reservations");
            System.out.println("2. Update Reservation Status");
            System.out.println("3. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> cateringDao.viewReservations();

                case 2 -> updateReservationStatus();

                case 3 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void updateReservationStatus() {

        cateringDao.viewReservations();

        int id = readInt("Enter reservation ID: ");

        System.out.println(
                "Statuses: PENDING, CONFIRMED, CANCELLED, COMPLETED"
        );

        String status = readText("Enter new status: ").toUpperCase();

        boolean success = cateringDao.updateReservationStatus(
                id,
                status
        );

        System.out.println(
                success ? "Reservation status updated."
                        : "Failed to update reservation."
        );
    }

    // =========================================
    // INVENTORY MANAGEMENT
    // =========================================

    private void manageInventory() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== INVENTORY MANAGEMENT ==========");
            System.out.println("1. Add Inventory");
            System.out.println("2. View Inventory");
            System.out.println("3. Update Inventory Quantity");
            System.out.println("4. Back");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> addInventory();

                case 2 -> cateringDao.viewInventory();

                case 3 -> updateInventory();

                case 4 -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addInventory() {

        String name = readText("Item name: ");
        double quantity = readDouble("Quantity: ");
        String unit = readText("Unit: ");
        double minimumStock = readDouble("Minimum stock: ");

        if (quantity < 0 || minimumStock < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }

        boolean success = cateringDao.addInventory(
                name,
                quantity,
                unit,
                minimumStock
        );

        System.out.println(
                success ? "Inventory saved successfully."
                        : "Failed to save inventory."
        );
    }

    private void updateInventory() {

        cateringDao.viewInventory();

        int id = readInt("Enter inventory ID: ");
        double quantity = readDouble("Enter new quantity: ");

        if (quantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }

        boolean success = cateringDao.updateInventory(id, quantity);

        System.out.println(
                success ? "Inventory updated successfully."
                        : "Failed to update inventory."
        );
    }

    // =========================================
    // ADMIN PROFILE
    // =========================================

    private void viewProfile() {

        System.out.println("\n========== ADMIN PROFILE ==========");
        System.out.println("ID       : " + admin.id());
        System.out.println("Username : " + admin.username());
        System.out.println("Role     : " + admin.role());
        System.out.println("Status   : " + admin.status());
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

    private double readDouble(String message) {

        while (true) {

            System.out.print(message);

            String value = scanner.nextLine().trim();

            try {
                return Double.parseDouble(value);

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}