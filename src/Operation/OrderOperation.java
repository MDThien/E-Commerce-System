import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.json.JSONObject;

import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.stage.Stage;

public class OrderOperation extends Order {

    private static OrderOperation instance;

    String orderId;
    String customerId;
    String productId;
    String createTime;
    String orderTime;

    public OrderOperation() {
    }

    public static OrderOperation getInstance() {
        if (instance == null) {
            instance = new OrderOperation();
        }
        
        return instance;
    }

    private Set<String> usedIds = new HashSet<>();
    private Random random = new Random();

    public String generateUniqueOrderId() {

        do {
            int number = random.nextInt(100000);
            orderId = "o_" + String.format("%05d", number);

        } while (usedIds.contains(orderId));

        usedIds.add(orderId);

        return orderId;
    }

    public boolean createAnOrder(String customerId, String productId, String createTime){

        if (createTime == null) {
            orderTime = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss")
            );
        } else {
            orderTime = createTime;
        }

        Order order = new Order(orderId, customerId, productId, orderTime);

        try (FileWriter writer = new FileWriter("data/orders.txt", true)) {
            writer.write(order.toString() + "\n");
            return true;

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteOrder(String orderId) {
        String filePath = "data/orders.txt";

        List<String> remainingLines = new ArrayList<>();
        boolean found = false;

        try (BufferedReader reader =
                 new BufferedReader(new FileReader(filePath))) {

            String line;

            while ((line = reader.readLine()) != null) {
                JSONObject json = new JSONObject(line);

                String currentOrderId = json.getString("order_id");

                if (currentOrderId.equals(orderId)) {
                found = true;
                } else {
                remainingLines.add(line);
                }
            }

        } catch (IOException e) {
            System.out.println("File reading error: " + e.getMessage());
            return false;
        }

        if (!found) {
        System.out.println("Cannot found Order!");
        return false;
        }
        // Ghi lại dữ liệu không trùng vào file
        try (BufferedWriter writer =
                 new BufferedWriter(new FileWriter(filePath))) {

            for (String line : remainingLines) {
                writer.write(line);
                writer.newLine();
            }
            System.out.println("Successfully deleted!");

        } catch (IOException e) {
            System.out.println("File writing error: " + e.getMessage());
            return false;
        }
        return true;
    }

    public OrderListResult getOrderList(String customerId, int pageNumber){
        
        List<Order> customerOrders = new ArrayList<>();

        try (BufferedReader reader =
            new BufferedReader(new FileReader("data/orders.txt"))) {

        String line;

        while ((line = reader.readLine()) != null) {

        JSONObject json = new JSONObject(line);

        String orderId = json.getString("order_id");
        String userId = json.getString("user_id");
        String proId = json.getString("pro_id");
        String orderTime = json.getString("order_time");
         if (userId.equals(customerId)) {

                Order order = new Order(
                    orderId,
                    userId,
                    proId,
                    orderTime
                );

                customerOrders.add(order);
            }
        }

        } catch (IOException e) {
            e.printStackTrace();
        }

    // Step 3: Calculate total pages
        int itemsPerPage = 10;

        int totalPages = (int) Math.ceil(
        (double) customerOrders.size() / itemsPerPage
        );

    // Step 4: Validate page number
        if (pageNumber < 1) {
        pageNumber = 1;
        }

        if (totalPages > 0 && pageNumber > totalPages) {
        pageNumber = totalPages;
        }

    // Step 5: Get orders of the requested page
        int startIndex = (pageNumber - 1) * itemsPerPage;

        int endIndex = Math.min(
            startIndex + itemsPerPage,
            customerOrders.size()
        );

        List<Order> pageOrders = new ArrayList<>();

        if (startIndex < customerOrders.size()) {
        pageOrders = customerOrders.subList(startIndex, endIndex);
        }

    // Step 6: Return OrderListResult
        return new OrderListResult(
            pageOrders,
            pageNumber,
            totalPages
        );
    }

    public void generateTestOrderData() {

        Random random = new Random();

        try {
        // Create data folder
            File folder = new File("data");

            if (!folder.exists()) {
                folder.mkdirs();
            }

        BufferedWriter customerWriter =
            new BufferedWriter(new FileWriter("data/users.txt"));

        BufferedWriter orderWriter =
            new BufferedWriter(new FileWriter("data/orders.txt"));

        int totalOrders = 0;

        // Generate 10 customers
        for (int i = 1; i <= 10; i++) {

            String customerId = String.format("u_%010d", i);

            // Save customer
            JSONObject customerJson = new JSONObject();
            customerJson.put("customer_id", customerId);

            customerWriter.write(customerJson.toString());
            customerWriter.newLine();

            // Random number of orders: 50 - 200
            int numberOfOrders = random.nextInt(151) + 50;

            // Generate orders
            for (int j = 1; j <= numberOfOrders; j++) {

                totalOrders++;

                String orderId = String.format(
                    "o_%05d", totalOrders
                );

                String productId = String.format(
                    "p%02d", random.nextInt(10) + 1
                );

                // Random date in 2026
                int dayOfYear = random.nextInt(365) + 1;

                LocalDate orderDate =
                    LocalDate.ofYearDay(2026, dayOfYear);

                String orderTime = orderDate.atTime(
                    random.nextInt(24),
                    random.nextInt(60),
                    random.nextInt(60)).format(DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss"));

                // Create JSON order
                JSONObject orderJson = new JSONObject();

                orderJson.put("order_id", orderId);
                orderJson.put("user_id", customerId);
                orderJson.put("pro_id", productId);
                orderJson.put("order_time", orderTime);

                // Write to orders.txt
                orderWriter.write(orderJson.toString());
                orderWriter.newLine();
            }

            System.out.println(
                customerId + " generated " + numberOfOrders + " orders."
            );
        }

        customerWriter.close();
        orderWriter.close();

        System.out.println("\n========== GENERATION COMPLETED ==========");
        System.out.println("Total customers: 10");
        System.out.println("Total orders: " + totalOrders);

        } catch (IOException e) {
            System.out.println("Error generating test data: " + e.getMessage());
        }
    }


    public void generateSingleCustomerConsumptionFigure(String customerId) {

    // Step 1: Load product prices from products.txt
    Map<String, Double> productPrices = new HashMap<>();

    try (BufferedReader br = new BufferedReader(
            new FileReader("data/products.txt"))) {

        String line;

        while ((line = br.readLine()) != null) {

            JSONObject productJson = new JSONObject(line);

            String productId = productJson.getString("pro_id");
            double price = productJson.getDouble("pro_current_price");

            productPrices.put(productId, price);
        }

    } catch (IOException e) {
        System.out.println("Error reading products.txt: "
                + e.getMessage());
        return;
    }

    // Step 2: Create array for monthly consumption
    double[] monthlyTotals = new double[12];

    // Step 3: Read orders from orders.txt
    try (BufferedReader br = new BufferedReader(
            new FileReader("data/orders.txt"))) {

        String line;

        while ((line = br.readLine()) != null) {

            JSONObject orderJson = new JSONObject(line);

            String userId = orderJson.getString("user_id");

            // Filter orders by customerId
            if (!userId.equals(customerId)) {
                continue;
            }

            String productId = orderJson.getString("pro_id");
            String orderTime = orderJson.getString("order_time");

            // Get product price
            Double price = productPrices.get(productId);

            if (price == null) {
                System.out.println("Product not found: " + productId);
                continue;
            }

            // Convert orderTime to LocalDate
            LocalDate date = LocalDate.parse(
                orderTime,
                DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss")
            );

            // Get month (0 - 11)
            int month = date.getMonthValue() - 1;

            // Calculate monthly consumption
            monthlyTotals[month] += price;
        }

    } catch (Exception e) {
        System.out.println("Error reading orders.txt: "
                + e.getMessage());
        return;
    }

    // Step 4: Create JavaFX chart
    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();

    xAxis.setLabel("Month");
    yAxis.setLabel("Total Consumption");

    BarChart<String, Number> barChart =
        new BarChart<>(xAxis, yAxis);

    barChart.setTitle(
        "Customer Consumption Figure - " + customerId
    );

    // Step 5: Create chart data
    XYChart.Series<String, Number> series =
        new XYChart.Series<>();

    series.setName("Consumption");

    String[] months = {
        "January", "February", "March",
        "April", "May", "June",
        "July", "August", "September",
        "October", "November", "December"
    };

    for (int i = 0; i < 12; i++) {

        series.getData().add(
            new XYChart.Data<>(
                months[i],
                monthlyTotals[i]
            )
        );
    }

    barChart.getData().add(series);

    // Step 6: Display chart
    Stage stage = new Stage();

    Scene scene = new Scene(barChart, 1000, 600);

    stage.setTitle("Customer Consumption Figure");
    stage.setScene(scene);
    stage.show();
    }


public void generateAllCustomersConsumptionFigure() {

    // Step 1: Load product prices from products.txt
    Map<String, Double> productPrices = new HashMap<>();

    try (BufferedReader br = new BufferedReader(
            new FileReader("data/products.txt"))) {

        String line;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty()) {
                continue;
            }

            JSONObject productJson = new JSONObject(line);

            String productId = productJson.getString("pro_id");
            double price = productJson.getDouble("pro_current_price");

            productPrices.put(productId, price);
        }

    } catch (Exception e) {
        System.out.println("Error reading products.txt: "
                + e.getMessage());
        return;
    }

    // Step 2: Create array for monthly consumption
    double[] monthlyTotals = new double[12];

    // Step 3: Read all orders from orders.txt
    try (BufferedReader br = new BufferedReader(
            new FileReader("data/orders.txt"))) {

        String line;

        while ((line = br.readLine()) != null) {

            if (line.trim().isEmpty()) {
                continue;
            }

            JSONObject orderJson = new JSONObject(line);

            String productId = orderJson.getString("pro_id");
            String orderTime = orderJson.getString("order_time");

            // Get product price
            Double price = productPrices.get(productId);

            if (price == null) {
                System.out.println("Product not found: " + productId);
                continue;
            }

            // Convert orderTime to LocalDate
            LocalDate date = LocalDate.parse(
                orderTime,
                DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss")
            );

            // Get month (0 - 11)
            int month = date.getMonthValue() - 1;

            // Calculate total consumption for each month
            monthlyTotals[month] += price;
        }

    } catch (Exception e) {
        System.out.println("Error reading orders.txt: "
                + e.getMessage());
        return;
    }

    // Step 4: Create JavaFX chart axes
    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();

    xAxis.setLabel("Month");
    yAxis.setLabel("Total Consumption");

    BarChart<String, Number> barChart =
        new BarChart<>(xAxis, yAxis);

    barChart.setTitle("All Customers Consumption Figure");

    barChart.setLegendVisible(false);
    barChart.setAnimated(false);

    // Step 5: Create chart data
    XYChart.Series<String, Number> series =
        new XYChart.Series<>();

    series.setName("Total Consumption");

    String[] months = {
        "January", "February", "March",
        "April", "May", "June",
        "July", "August", "September",
        "October", "November", "December"
    };

    // Add monthly consumption to chart
    for (int i = 0; i < 12; i++) {

        series.getData().add(
            new XYChart.Data<>(
                months[i],
                monthlyTotals[i]
            )
        );
    }

    barChart.getData().add(series);

    // Step 6: Display chart
    Stage stage = new Stage();

    Scene scene = new Scene(barChart, 1000, 600);

    stage.setTitle("All Customers Consumption");
    stage.setScene(scene);
    stage.show();
    }


    public void generateAllTop10BestSellersFigure() {

    // Step 1: Count the number of sales for each product
    Map<String, Integer> productSales = new HashMap<>();

    try (BufferedReader br = new BufferedReader(
            new FileReader("data/orders.txt"))) {

        String line;

        while ((line = br.readLine()) != null) {

            JSONObject orderJson = new JSONObject(line);

            String productId = orderJson.getString("pro_id");

            // Increase sales count
            productSales.put(
                productId,
                productSales.getOrDefault(productId, 0) + 1
            );
        }

    } catch (Exception e) {
        System.out.println("Error reading orders.txt: "
                + e.getMessage());
        return;
    }

    // Step 2: Sort products by sales in descending order
    List<Map.Entry<String, Integer>> sortedProducts =
        new ArrayList<>(productSales.entrySet());

    sortedProducts.sort((a, b) -> {
        int result = Integer.compare(b.getValue(), a.getValue());

        // Sort by product ID if sales are equal
        if (result == 0) {
            return a.getKey().compareTo(b.getKey());
        }

        return result;
    });

    // Step 3: Get top 10 products
    int topCount = Math.min(10, sortedProducts.size());

    if (topCount == 0) {
        System.out.println("No order data found.");
        return;
    }

    // Step 4: Create JavaFX chart axes
    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();

    xAxis.setLabel("Product ID");
    yAxis.setLabel("Number of Sales");

    BarChart<String, Number> barChart =
        new BarChart<>(xAxis, yAxis);

    barChart.setTitle("Top 10 Best-Selling Products");
    barChart.setLegendVisible(false);
    barChart.setAnimated(false);

    // Step 5: Create chart series
    XYChart.Series<String, Number> series =
        new XYChart.Series<>();

    series.setName("Sales");

    // Store product IDs in sorted order
    List<String> productIds = new ArrayList<>();

    for (int i = 0; i < topCount; i++) {

        Map.Entry<String, Integer> entry =
            sortedProducts.get(i);

        productIds.add(entry.getKey());
    }

    xAxis.setCategories(
        javafx.collections.FXCollections.observableArrayList(productIds));

    // Add top 10 products to chart
    for (int i = 0; i < topCount; i++) {

        Map.Entry<String, Integer> entry =
            sortedProducts.get(i);

        series.getData().add(
            new XYChart.Data<>(
                entry.getKey(),
                entry.getValue()
            )
        );

        System.out.println(
            (i + 1) + ". " + entry.getKey()
            + " - " + entry.getValue() + " sales"
        );
    }

    barChart.getData().add(series);

    // Step 6: Display chart
    Stage stage = new Stage();

    Scene scene = new Scene(barChart, 1000, 600);

    stage.setTitle("Top 10 Best-Selling Products");
    stage.setScene(scene);
    stage.show();
    }


    public void deleteAllOrders() {

    try (BufferedWriter bw = new BufferedWriter(
            new FileWriter("data/orders.txt", false))) {

        // Clear all data in orders.txt
        bw.write("");
        bw.flush();

        System.out.println("All orders have been deleted successfully!");

    } catch (IOException e) {
        System.out.println("Error deleting orders: " + e.getMessage());
    }
    }
}
