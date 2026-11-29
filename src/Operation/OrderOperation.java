import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.json.JSONObject;

public class OrderOperation extends Order {

    private static OrderOperation instance;

    String orderId;
    String customerId;
    String productId;
    String createTime;
    String orderTime;

    private OrderOperation() {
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
}
