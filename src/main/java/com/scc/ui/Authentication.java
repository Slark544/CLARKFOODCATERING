
package com.scc.ui;

import com.scc.dao.UserDao;
import com.scc.dao.CateringDao;
import com.scc.dao.ActivityLogDao;

import com.scc.model.User;
import com.scc.model.Role;

import java.util.Optional;
import java.util.Scanner;

public class Authentication {

    private final Scanner scanner = new Scanner(System.in);

    private final UserDao userDao;
    private final CateringDao cateringDao;
    private final ActivityLogDao activityLogDao;

    // =========================================
    // CONSTRUCTORS
    // =========================================

    public Authentication() {
        this.userDao = new UserDao();
        this.cateringDao = new CateringDao();
        this.activityLogDao = new ActivityLogDao();
    }

    public Authentication(UserDao userDao, CateringDao cateringDao) {
        this.userDao = userDao;
        this.cateringDao = cateringDao;
        this.activityLogDao = new ActivityLogDao();
    }

    // =========================================
    // START AUTHENTICATION
    // =========================================

    public void start() {
        showMenu();
    }

    public void run() {
        showMenu();
    }

    public void showMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n==================================");
            System.out.println("       FOOD CATERING SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Login");
            System.out.println("2. Register Customer Account");
            System.out.println("3. Exit");
            System.out.println("==================================");

            int choice = readInt("Enter choice: ");

            switch (choice) {

                case 1 -> login();

                case 2 -> register();

                case 3 -> {
                    System.out.println("Thank you for using the system!");
                    running = false;
                }

                default ->
                        System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // =========================================
    // LOGIN
    // =========================================

    private void login() {

        System.out.println("\n========== LOGIN ==========");

        String username = readText("Enter username: ");
        String password = readText("Enter password: ");

        Optional<User> result = userDao.login(username, password);

        if (result.isEmpty()) {

            System.out.println("\nLogin failed!");

            System.out.println(
                    "Incorrect username/password or your account is not approved."
            );

            return;
        }

        User loggedInUser = result.get();

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + loggedInUser.username());

        activityLogDao.logAction(
                loggedInUser.id(),
                "LOGIN",
                loggedInUser.username() + " logged into the system."
        );

        openDashboard(loggedInUser);
    }

    // =========================================
    // DASHBOARD ROUTING
    // =========================================


    private void openDashboard(User loggedInUser) {

        switch (loggedInUser.role()) {

            case ADMIN -> {
                AdminMenu adminMenu = new AdminMenu(
                        scanner,
                        userDao,
                        cateringDao,
                        loggedInUser
                );
                adminMenu.showMenu();
            }

            case STAFF -> {
                StaffMenu staffMenu = new StaffMenu(loggedInUser);
                staffMenu.showMenu();
            }

            case CUSTOMER -> {
                CustomerMenu customerMenu = new CustomerMenu(loggedInUser);
                customerMenu.showMenu();
            }

            default ->
                    System.out.println("Invalid user role.");
        }

        activityLogDao.logAction(
                loggedInUser.id(),
                "LOGOUT",
                loggedInUser.username() + " logged out of the system."
        );

        System.out.println("\nYou have returned to the main menu.");
    }


    // =========================================
    // CUSTOMER REGISTRATION
    // =========================================

    private void register() {

        System.out.println("\n========== CUSTOMER REGISTRATION ==========");

        String username = readText("Enter username: ");

        if (userDao.usernameExists(username)) {
            System.out.println("Username already exists.");
            return;
        }

        String password = readText("Enter password: ");
        String confirmPassword = readText("Confirm password: ");

        if (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match.");
            return;
        }

        boolean success = userDao.register(
                username,
                password,
                Role.CUSTOMER
        );

        if (success) {

            System.out.println("\nRegistration successful!");

            System.out.println(
                    "Your account is PENDING approval."
            );

            System.out.println(
                    "Please wait for the administrator to approve your account."
            );

        } else {
            System.out.println("Registration failed. Please try again.");
        }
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