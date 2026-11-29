package Operation;

import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import Model.Order;
import Model.Product;
import Model.Customer;
import Model.User;
import org.json.JSONObject;

public class OrderOperation {
    private static final OrderOperation instance = new OrderOperation();
    private static final String FILE = "data/orders.txt";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd-MM-uuuu_HH:mm:ss").withResolverStyle(java.time.format.ResolverStyle.STRICT);
    private final Random random = new Random();
    private final Set<String> issuedIds = new HashSet<>();
    private OrderOperation() {}
    public static OrderOperation getInstance() { return instance; }

    private List<Order> readOrders() {
        List<Order> orders = new ArrayList<>();
        File file = new File(FILE);
        if (!file.exists()) return orders;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {
            String line;
            int lineNumber = 0;
            while ((line = r.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) line = line.substring(1);
                if (line.trim().isEmpty()) continue;
                try {
                    JSONObject j = new JSONObject(line);
                    orders.add(new Order(j.getString("order_id"), j.getString("user_id"),
                            j.getString("pro_id"), j.getString("order_time")));
                } catch (org.json.JSONException e) {
                    throw new IllegalStateException("Invalid order JSON at line " + lineNumber, e);
                }
            }
        } catch (IOException e) { throw new UncheckedIOException(e); }
        return orders;
    }
    private void writeOrders(List<Order> orders) throws IOException {
        File dir = new File("data");
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IOException("Cannot create data directory");
        java.nio.file.Path destination = java.nio.file.Path.of(FILE);
        java.nio.file.Path temp = java.nio.file.Files.createTempFile(destination.getParent(), "orders-", ".tmp");
        try {
            try (BufferedWriter w = java.nio.file.Files.newBufferedWriter(temp, java.nio.charset.StandardCharsets.UTF_8)) {
                for (Order order : orders) { w.write(order.toString()); w.newLine(); }
            }
            try {
                java.nio.file.Files.move(temp, destination, java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                java.nio.file.Files.move(temp, destination, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } finally { java.nio.file.Files.deleteIfExists(temp); }
    }
    public synchronized String generateUniqueOrderId() {
        for (Order o : readOrders()) issuedIds.add(o.getOrderId());
        return nextId();
    }
    private String nextId() {
        if (issuedIds.size() >= 100000) throw new IllegalStateException("No order IDs available");
        String id;
        do { id = String.format(Locale.ROOT, "o_%05d", random.nextInt(100000)); }
        while (!issuedIds.add(id));
        return id;
    }
    /** Creates one order only if its customer and product exist. */
    public boolean createAnOrder(String customerId, String productId, String createTime) {
        if (customerId == null || productId == null) return false;
        try {
            boolean exists = false;
            for (JSONObject j : UserOperation.getInstance().readAllUsers()) {
                if (customerId.equals(j.getString("user_id")) && "customer".equals(j.getString("user_role"))) {
                    exists = true; break;
                }
            }
            if (!exists || ProductOperation.getInstance().getProductById(productId) == null) return false;
            String time = createTime == null ? LocalDateTime.now().format(FORMAT) : createTime;
            LocalDateTime.parse(time, FORMAT);
            List<Order> orders = readOrders();
            orders.add(new Order(generateUniqueOrderId(), customerId, productId, time));
            writeOrders(orders);
            return true;
        } catch (IOException | RuntimeException e) { return false; }
    }
    public boolean deleteOrder(String orderId) {
        if (orderId == null) return false;
        try {
            List<Order> orders = readOrders();
            if (!orders.removeIf(o -> orderId.equals(o.getOrderId()))) return false;
            writeOrders(orders); return true;
        } catch (IOException | RuntimeException e) { return false; }
    }
    /** Null customerId is the admin-only all-orders query used by Main. */
    public OrderListResult getOrderList(String customerId, int pageNumber) {
        List<Order> orders = readOrders();
        if (customerId != null) orders.removeIf(o -> !customerId.equals(o.getUserId()));
        int total = (orders.size() + 9) / 10;
        if (total == 0) return new OrderListResult(new ArrayList<>(), 0, 0);
        int page = Math.max(1, Math.min(total, pageNumber));
        int start = (page - 1) * 10;
        return new OrderListResult(new ArrayList<>(orders.subList(start, Math.min(start + 10, orders.size()))), page, total);
    }
    /** Adds ten new test customers and 50–200 orders per customer, preserving existing data. */
    public void generateTestOrderData() {
        List<Product> products = ProductOperation.getInstance().getProductListByKeyword("");
        if (products.isEmpty()) throw new IllegalStateException("Import products first");
        CustomerOperation customers = CustomerOperation.getInstance();
        UserOperation users = UserOperation.getInstance();
        List<Order> orders = readOrders();
        for (Order order : orders) issuedIds.add(order.getOrderId());
        int year = LocalDate.now().getYear();
        int days = LocalDate.of(year, 1, 1).lengthOfYear();
        for (int i = 0; i < 10; i++) {
            String username;
            do {
                StringBuilder b = new StringBuilder("test_");
                for (int j = 0; j < 8; j++) b.append((char) ('a' + random.nextInt(26)));
                username = b.toString();
            } while (users.checkUsernameExist(username));
            if (!customers.registerCustomer(username, "Test123", username + "@example.com", "0412345678"))
                throw new IllegalStateException("Cannot register test customer");
            User u = users.login(username, "Test123");
            if (!(u instanceof Customer)) throw new IllegalStateException("Cannot retrieve test customer");
            int count = 50 + random.nextInt(151);
            for (int j = 0; j < count; j++) {
                Product product = products.get(random.nextInt(products.size()));
                String time = LocalDate.ofYearDay(year, 1 + random.nextInt(days))
                        .atTime(random.nextInt(24), random.nextInt(60), random.nextInt(60)).format(FORMAT);
                orders.add(new Order(nextId(), u.getUserId(), product.getProId(), time));
            }
        }
        try { writeOrders(orders); } catch (IOException e) { throw new UncheckedIOException(e); }
    }
    private double[] monthlyTotals(String customerId) {
        Map<String, Double> prices = new HashMap<>();
        for (Product p : ProductOperation.getInstance().getProductListByKeyword("")) prices.put(p.getProId(), p.getProCurrentPrice());
        double[] totals = new double[12];
        for (Order o : readOrders()) {
            if (customerId != null && !customerId.equals(o.getUserId())) continue;
            Double price = prices.get(o.getProId());
            if (price == null) continue; // Deleted products have no available price in the specified schema.
            int month = LocalDateTime.parse(o.getOrderTime(), FORMAT).getMonthValue();
            totals[month - 1] += price;
        }
        return totals;
    }
    private void consumptionFigure(String customerId, String file, String title) {
        double[] totals = monthlyTotals(customerId);
        Map<String,Double> values = new LinkedHashMap<>();
        for (int i = 0; i < 12; i++) values.put(Month.of(i+1).name(),totals[i]);
        ProductOperation.getInstance().barFigure(file,title,"Month","Consumption",values);
    }
    public void generateSingleCustomerConsumptionFigure(String customerId) {
        if (customerId == null || !customerId.matches("u_[0-9]{10}")) throw new IllegalArgumentException("Invalid customer ID");
        consumptionFigure(customerId, "consumption_" + customerId + ".png", "Customer Consumption — " + customerId);
    }
    public void generateAllCustomersConsumptionFigure() {
        consumptionFigure(null, "all_customers_consumption.png", "All Customers Consumption");
    }
    public void generateAllTop10BestSellersFigure() {
        Map<String,Integer> counts = new HashMap<>();
        for (Order o : readOrders()) counts.merge(o.getProId(), 1, Integer::sum);
        List<Map.Entry<String,Integer>> ranked = new ArrayList<>(counts.entrySet());
        ranked.sort(Map.Entry.<String,Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()));
        Map<String,Integer> values = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(10,ranked.size()); i++) values.put(ranked.get(i).getKey(),ranked.get(i).getValue());
        ProductOperation.getInstance().barFigure("top_10_best_sellers.png","Top 10 Best Sellers","Product ID","Sales",values);
    }
    public void deleteAllOrders() {
        try { writeOrders(new ArrayList<>()); } catch (IOException e) { throw new UncheckedIOException(e); }
    }
}
