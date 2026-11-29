import java.io.*;
import java.util.*;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

public class Main extends Application {

    private Scanner scanner = new Scanner(System.in);

    // Create OrderOperation object
    private OrderOperation orderOperation = OrderOperation.getInstance();

    private String currentCustomerId = "";

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        Platform.setImplicitExit(false);

        // Run console menu in a separate thread
        Thread menuThread = new Thread(() -> {
            try {
                mainMenu();
            } finally {
                Platform.exit();
            }
        });

        menuThread.setDaemon(false);
        menuThread.start();
    }

    // ==========================================
    // MAIN MENU
    // ==========================================

    public void mainMenu() {

        while (true) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Quit");

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    login();
                    break;

                case 2:
                    register();
                    break;

                case 3:
                    System.out.println("Goodbye!");
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ==========================================
    // LOGIN
    // ==========================================

    private void login() {

    System.out.println("\n========== LOGIN ==========");

    System.out.print("Enter username and password: ");

    String input = scanner.nextLine().trim();
    String[] credentials = input.split("\\s+", 2);

    if (credentials.length < 2) {
        System.out.println("Invalid input. Please enter username and password.");
        return;
    }

    String username = credentials[0];
    String password = credentials[1];

    User user = UserOperation.getInstance()
            .login(username, password);

    if (user == null) {
        System.out.println("Invalid username or password.");
        return;
    }

    System.out.println("Login successful. Welcome, "
            + user.getUserName() + "!");

    if (user instanceof Admin) {

        adminMenu();

    } else if (user instanceof Customer) {

        Customer customer = (Customer) user;
        currentCustomerId = customer.getUserId();

        customerMenu();
    }
}

    // ==========================================
    // REGISTER
    // ==========================================

    private void register() {

        System.out.println("\n========== REGISTER ==========");

        // TODO:
        // Connect this method to your actual registration function.
        // Admin accounts must not be allowed to register.

        System.out.println("Registration function is not connected yet.");
    }

    // ==========================================
    // ADMIN MENU
    // ==========================================

    public void adminMenu() {

        while (true) {

            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Show products");
            System.out.println("2. Add customers");
            System.out.println("3. Show customers");
            System.out.println("4. Show orders");
            System.out.println("5. Generate test data");
            System.out.println("6. Generate all statistical figures");
            System.out.println("7. Delete all data");
            System.out.println("8. Logout");

            int choice = readInt("Enter your choice: ");

            switch (choice) {

                case 1:
                    showProducts("");
                    break;

                case 2:
                    addCustomers();
                    break;

                case 3:
                    showCustomers();
                    break;

                case 4:
                    showAllOrders();
                    break;

                case 5:
                    orderOperation.generateTestOrderData();
                    break;

                case 6:
                    generateAllStatisticalFigures();
                    break;

                case 7:
                    deleteAllData();
                    break;

                case 8:
                    System.out.println("Admin logged out successfully.");
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ==========================================
    // CUSTOMER MENU
    // ==========================================

    public void customerMenu() {

        while (true) {

            System.out.println("\n========== CUSTOMER MENU ==========");
            System.out.println("1. Show profile");
            System.out.println("2. Update profile");
            System.out.println("3. Show products");
            System.out.println("4. Show history orders");
            System.out.println("5. Generate all consumption figures");
            System.out.println("6. Logout");

            // Read the entire input line
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine().trim();

            String[] parts = input.split("\\s+", 2);

            int choice;

            try {
                choice = Integer.parseInt(parts[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice.");
                continue;
            }

            switch (choice) {

                case 1:
                    showProfile();
                    break;

                case 2:
                    updateProfile();
                    break;

                case 3:
                    String keyword =
                        parts.length > 1 ? parts[1] : "";

                    showProducts(keyword);
                    break;

                case 4:
                    showOrderHistory();
                    break;

                case 5:
                    generateCustomerConsumptionFigure();
                    break;

                case 6:
                    System.out.println("Customer logged out successfully.");
                    currentCustomerId = "";
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // ==========================================
    // SHOW PRODUCTS
    // ==========================================

    private void showProducts(String keyword) {

        System.out.println("\n========== PRODUCT LIST ==========");

        File file = new File("data/products.txt");

        if (!file.exists()) {
            System.out.println("products.txt does not exist.");
            return;
        }

        boolean found = false;

        try (BufferedReader br = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (keyword.isEmpty() ||
                    line.toLowerCase().contains(keyword.toLowerCase())) {

                    System.out.println(line);
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No products found.");
            }

        } catch (IOException e) {
            System.out.println("Error reading products: "
                    + e.getMessage());
        }
    }

    // ==========================================
    // SHOW CUSTOMERS
    // ==========================================

    private void showCustomers() {

        System.out.println("\n========== CUSTOMER LIST ==========");

        displayFile("data/users.txt");
    }

    // ==========================================
    // SHOW ALL ORDERS
    // ==========================================

    private void showAllOrders() {

        System.out.println("\n========== ORDER LIST ==========");

        displayFile("data/orders.txt");
    }

    // ==========================================
    // SHOW ORDER HISTORY
    // ==========================================

    private void showOrderHistory() {

        System.out.println("\n========== ORDER HISTORY ==========");

        int totalPages;

        try {
            OrderListResult firstResult =
                orderOperation.getOrderList(currentCustomerId, 1);

            totalPages = firstResult.getTotalPages();

        } catch (Exception e) {
            System.out.println("Cannot retrieve order history: "
                    + e.getMessage());
            return;
        }

        if (totalPages == 0) {
            System.out.println("You have no orders.");
            return;
        }

        int page = 1;

        while (true) {

            OrderListResult result =
                orderOperation.getOrderList(currentCustomerId, page);

            System.out.println("\nPage " + page + " / " + totalPages);

            for (Order order : result.getOrders()) {
                System.out.println(order);
            }

            System.out.println("\nN. Next page");
            System.out.println("P. Previous page");
            System.out.println("Q. Back to Customer Menu");

            String command = scanner.nextLine().trim();

            if (command.equalsIgnoreCase("N")) {

                if (page < totalPages) {
                    page++;
                } else {
                    System.out.println("This is the last page.");
                }

            } else if (command.equalsIgnoreCase("P")) {

                if (page > 1) {
                    page--;
                } else {
                    System.out.println("This is the first page.");
                }

            } else if (command.equalsIgnoreCase("Q")) {
                return;

            } else {
                System.out.println("Invalid command.");
            }
        }
    }

    // ==========================================
    // SHOW PROFILE
    // ==========================================

    private void showProfile() {

        // TODO:
        // Connect to your Customer profile method.

        System.out.println("Show profile function is not connected yet.");
    }

    // ==========================================
    // UPDATE PROFILE
    // ==========================================

    private void updateProfile() {

        // TODO:
        // Connect to your Customer update method.

        System.out.println("Update profile function is not connected yet.");
    }

    // ==========================================
    // ADD CUSTOMERS
    // ==========================================

    private void addCustomers() {

        // TODO:
        // Connect to your Customer creation method.

        System.out.println("Add customers function is not connected yet.");
    }

    // ==========================================
    // GENERATE TEST DATA
    // ==========================================

    // Uses orderOperation.generateTestOrderData()

    // ==========================================
    // GENERATE ALL STATISTICAL FIGURES
    // ==========================================

    private void generateAllStatisticalFigures() {

        System.out.println("Generating statistical figures...");

        Platform.runLater(() -> {

            try {
                orderOperation.generateAllCustomersConsumptionFigure();
            } catch (Exception e) {
                System.out.println("Error generating consumption figure: "
                        + e.getMessage());
            }

            try {
                orderOperation.generateAllTop10BestSellersFigure();
            } catch (Exception e) {
                System.out.println("Error generating best sellers figure: "
                        + e.getMessage());
            }

        });
    }

    // ==========================================
    // GENERATE CUSTOMER CONSUMPTION FIGURE
    // ==========================================

    private void generateCustomerConsumptionFigure() {

        String customerId = currentCustomerId;

        Platform.runLater(() -> {

            try {
                orderOperation.generateSingleCustomerConsumptionFigure(
                    customerId
                );

            } catch (Exception e) {
                System.out.println("Error generating figure: "
                        + e.getMessage());
            }
        });

        System.out.println("Generating your consumption figure...");
    }

    // ==========================================
    // DELETE ALL DATA
    // ==========================================

    private void deleteAllData() {

        System.out.println("\nWARNING: This operation will delete all orders.");
        System.out.print("Type YES to confirm: ");

        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("YES")) {

            orderOperation.deleteAllOrders();

            System.out.println("Order data has been deleted.");

        } else {
            System.out.println("Delete operation cancelled.");
        }
    }

    // ==========================================
    // DISPLAY FILE
    // ==========================================

    private void displayFile(String filePath) {

        File file = new File(filePath);

        if (!file.exists()) {
            System.out.println("File does not exist: " + filePath);
            return;
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader(file))) {

            String line;
            boolean found = false;

            while ((line = br.readLine()) != null) {
                System.out.println(line);
                found = true;
            }

            if (!found) {
                System.out.println("File is empty.");
            }

        } catch (IOException e) {
            System.out.println("Error reading file: "
                    + e.getMessage());
        }
    }

    // ==========================================
    // INPUT HELPER
    // ==========================================

    private int readInt(String message) {

        while (true) {

            System.out.print(message);

            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input.trim());

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readLine(String message) {

        System.out.print(message);

        return scanner.nextLine().trim();
    }
}
