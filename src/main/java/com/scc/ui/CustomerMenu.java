
package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.CateringDao;
import com.scc.model.Role;
import com.scc.model.User;

import java.util.Scanner;

public class CustomerMenu {

    private final Scanner scanner = new Scanner(System.in);
    private final User user;

    private final CateringDao cateringDao = new CateringDao();
    private final ActivityLogDao activityLogDao = new ActivityLogDao();

    public CustomerMenu(User user) {
        this.user = user;
    }

    public void run() {
        showMenu();
    }

    public void showMenu() {

        if (user == null || user.role() != Role.CUSTOMER) {
            System.out.println("Access denied. Customer account required.");
            return;
        }

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("        CUSTOMER DASHBOARD");
            System.out.println("==================================");
            System.out.println("Welcome, " + user.username());
            System.out.println("----------------------------------");
            System.out.println("1. Add Food");
            System.out.println("2. View Foods");
            System.out.println("3. Update Food");
            System.out.println("4. Delete Food");
            System.out.println("5. My Profile");
            System.out.println("6. Logout");
            System.out.println("==================================");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> addFood();

                case 2 -> viewFoods();

                case 3 -> updateFood();

                case 4 -> deleteFood();

                case 5 -> viewProfile();

                case 6 -> {
                    System.out.println("Logging out...");
                    running = false;
                }

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // =========================================
    // CREATE FOOD
    // =========================================

    private void addFood() {

        System.out.println("\n========== ADD FOOD ==========");

        String name = readText("Enter food name: ");
        String description = readText("Enter description: ");
        String category = readText("Enter category: ");
        double price = readDouble("Enter food price: ");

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

        if (success) {

            System.out.println("Food added successfully.");

            activityLogDao.logAction(
                    user.id(),
                    "ADD FOOD",
                    "Customer added food: " + name
            );

        } else {
            System.out.println("Failed to add food.");
        }
    }

    // =========================================
    // READ FOODS
    // =========================================

    private void viewFoods() {

        System.out.println("\n========== AVAILABLE FOODS ==========");

        cateringDao.viewFoods();
    }

    // =========================================
    // UPDATE FOOD
    // =========================================

    private void updateFood() {

        System.out.println("\n========== UPDATE FOOD ==========");

        cateringDao.viewFoods();

        int foodId = readInt("Enter food ID to update: ");

        String name = readText("Enter new food name: ");
        String description = readText("Enter new description: ");
        String category = readText("Enter new category: ");
        double price = readDouble("Enter new price: ");

        if (price <= 0) {
            System.out.println("Price must be greater than zero.");
            return;
        }

        boolean success = cateringDao.updateFood(
                foodId,
                name,
                description,
                category,
                price
        );

        if (success) {

            System.out.println("Food updated successfully.");

            activityLogDao.logAction(
                    user.id(),
                    "UPDATE FOOD",
                    "Customer updated food ID: " + foodId
            );

        } else {
            System.out.println("Unable to update food. Food ID may not exist.");
        }
    }

    // =========================================
    // DELETE FOOD
    // =========================================

    private void deleteFood() {

        System.out.println("\n========== DELETE FOOD ==========");

        cateringDao.viewFoods();

        int foodId = readInt("Enter food ID to delete: ");

        String confirm = readText(
                "Are you sure you want to delete this food? (Y/N): "
        );

        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Delete cancelled.");
            return;
        }

        boolean success = cateringDao.deleteFood(foodId);

        if (success) {

            System.out.println("Food deleted successfully.");

            activityLogDao.logAction(
                    user.id(),
                    "DELETE FOOD",
                    "Customer deleted food ID: " + foodId
            );

        } else {
            System.out.println("Unable to delete food.");
        }
    }

    // =========================================
    // VIEW PROFILE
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

    private double readDouble(String message) {

        while (true) {

            System.out.print(message);
            String value = scanner.nextLine().trim();

            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid price.");
            }
        }
    }
}