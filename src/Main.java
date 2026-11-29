import Model.*;
import Operation.*;
import java.util.*;
import java.util.function.IntFunction;

public class Main {
    private final IOInterface io = IOInterface.getInstance();
    private final UserOperation users = UserOperation.getInstance();
    private final CustomerOperation customers = CustomerOperation.getInstance();
    private final ProductOperation products = ProductOperation.getInstance();
    private final OrderOperation orders = OrderOperation.getInstance();

    public static void main(String[] args) {
        Main app = new Main();
        try {
            AdminOperation.getInstance().registerAdmin();
            app.mainMenu();
        } catch (NoSuchElementException e) {
            app.io.printMessage("Input ended. Goodbye!");
        } catch (RuntimeException e) {
            app.error(e);
        } finally {
            app.products.shutdownJavaFX();
        }
    }
    private void error(RuntimeException e) {
        io.printErrorMessage("Operation", e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
    }
    private void result(String action, boolean ok) { io.printMessage(action + (ok ? " successful." : " failed.")); }
    private void mainMenu() {
        while (true) {
            io.mainMenu();
            String choice = io.getUserInput("Enter your choice: ", 1)[0];
            try {
                switch (choice) {
                    case "1" -> login();
                    case "2" -> register();
                    case "3" -> { io.printMessage("Goodbye!"); return; }
                    default -> io.printMessage("Invalid choice.");
                }
            } catch (NoSuchElementException e) { throw e; }
            catch (RuntimeException e) { error(e); }
        }
    }
    private void login() {
        String[] a = io.getUserInput("Username password: ", 2);
        User user = users.login(a[0], a[1]);
        if (user == null) { io.printMessage("Invalid username or password."); return; }
        io.printMessage("Login successful. Welcome, " + user.getUserName() + "!");
        if (user instanceof Admin) adminMenu();
        else if (user instanceof Customer customer) customerMenu(customer);
    }
    private void register() {
        String[] a = io.getUserInput("Username password email mobile: ", 4);
        result("Registration", customers.registerCustomer(a[0],a[1],a[2],a[3]));
    }
    private void adminMenu() {
        while (true) {
            io.adminMenu();
            String choice = io.getUserInput("Enter your choice: ",1)[0];
            try {
                switch (choice) {
                    case "1" -> showProducts("", null);
                    case "2" -> register();
                    case "3" -> showCustomers();
                    case "4" -> showOrders(null);
                    case "5" -> { orders.generateTestOrderData(); io.printMessage("Test data generated."); }
                    case "6" -> generateFigures();
                    case "7" -> deleteAllData();
                    case "8" -> { return; }
                    default -> io.printMessage("Invalid choice.");
                }
            } catch (NoSuchElementException e) { throw e; }
            catch (RuntimeException e) { error(e); }
            catch (LinkageError e) { io.printErrorMessage("JavaFX", "Check JavaFX SDK/JDK compatibility: " + e.getMessage()); }
        }
    }
    private void customerMenu(Customer customer) {
        while (true) {
            io.customerMenu();
            String[] a = io.readLine("Enter your choice: ").split("\\s+",2);
            try {
                switch (a[0]) {
                    case "1" -> io.printObject(customer);
                    case "2" -> {
                        String[] update = io.getUserInput("Field (user_name/user_password/user_email/user_mobile) and value: ",2);
                        result("Update", customers.updateProfile(update[0],update[1],customer));
                    }
                    case "3" -> showProducts(a.length > 1 ? a[1] : "", customer);
                    case "4" -> showOrders(customer);
                    case "5" -> { orders.generateSingleCustomerConsumptionFigure(customer.getUserId()); io.printMessage("Saved to data/figure."); }
                    case "6" -> { return; }
                    default -> io.printMessage("Invalid choice.");
                }
            } catch (NoSuchElementException e) { throw e; }
            catch (RuntimeException e) { error(e); }
            catch (LinkageError e) { io.printErrorMessage("JavaFX", "Check JavaFX SDK/JDK compatibility: " + e.getMessage()); }
        }
    }
    // Each list uses the same pagination navigation while retaining its role-specific actions.
    private void browse(String role, String type, IntFunction<Page> load, String actions, java.util.function.Consumer<String[]> action) {
        int page = 1;
        while (true) {
            Page p = load.apply(page);
            io.showList(role,type,p.rows,p.current,p.total);
            String[] cmd = io.getUserInput("N next | P previous | Q back" + actions + ": ",2);
            switch (cmd[0].toUpperCase(Locale.ROOT)) {
                case "Q" -> { return; }
                case "N" -> page = Math.max(1,Math.min(p.total,p.current+1));
                case "P" -> page = Math.max(1,p.current-1);
                default -> action.accept(cmd);
            }
        }
    }
    private record Page(List<?> rows, int current, int total) {}
    private void showProducts(String keyword, Customer customer) {
        boolean admin = customer == null;
        browse(admin ? "admin" : "customer", "product", n -> {
            if (keyword.isEmpty()) {
                ProductListResult r = products.getProductList(n);
                return new Page(r.getProductList(),r.getCurrentPage(),r.getTotalPages());
            }
            List<Product> found = products.getProductListByKeyword(keyword);
            int total = (found.size()+9)/10;
            if (total == 0) return new Page(List.of(),0,0);
            int page = Math.max(1,Math.min(n,total));
            int start = (page-1)*10;
            return new Page(found.subList(start,Math.min(start+10,found.size())),page,total);
        }, admin ? " | D productId delete | I import" : " | B productId buy", cmd -> {
            if (admin && cmd[0].equalsIgnoreCase("D")) result("Delete product",products.deleteProduct(cmd[1]));
            else if (admin && cmd[0].equalsIgnoreCase("I")) { products.extractProductsFromFiles(); io.printMessage("Import completed."); }
            else if (!admin && cmd[0].equalsIgnoreCase("B")) result("Order",orders.createAnOrder(customer.getUserId(),cmd[1],null));
            else io.printMessage("Invalid command.");
        });
    }
    private void showCustomers() {
        browse("admin","customer",n -> {
            CustomerListResult r = customers.getCustomerList(n);
            return new Page(r.getCustomerList(),r.getCurrentPage(),r.getTotalPages());
        }," | D customerId delete",cmd -> {
            if (cmd[0].equalsIgnoreCase("D")) result("Delete customer",customers.deleteCustomer(cmd[1]));
            else io.printMessage("Invalid command.");
        });
    }
    private void showOrders(Customer customer) {
        boolean admin = customer == null;
        browse(admin ? "admin" : "customer","order",n -> {
            OrderListResult r = orders.getOrderList(admin ? null : customer.getUserId(),n);
            return new Page(r.getOrders(),r.getCurrentPage(),r.getTotalPages());
        },admin ? " | D orderId delete" : "",cmd -> {
            if (admin && cmd[0].equalsIgnoreCase("D")) result("Delete order",orders.deleteOrder(cmd[1]));
            else io.printMessage("Invalid command.");
        });
    }
    private void generateFigures() {
        products.generateCategoryFigure(); products.generateDiscountFigure();
        products.generateLikesCountFigure(); products.generateDiscountLikesCountFigure();
        orders.generateAllCustomersConsumptionFigure(); orders.generateAllTop10BestSellersFigure();
        CustomerListResult first = customers.getCustomerList(1);
        for (int page = 1; page <= first.getTotalPages(); page++) {
            for (Customer c : customers.getCustomerList(page).getCustomerList())
                orders.generateSingleCustomerConsumptionFigure(c.getUserId());
        }
        io.printMessage("Figures saved to data/figure.");
    }
    private void deleteAllData() {
        if (!"YES".equals(io.readLine("Delete all orders, products and customers (keep admins)? Type YES: "))) {
            io.printMessage("Cancelled."); return;
        }
        orders.deleteAllOrders(); products.deleteAllProducts(); customers.deleteAllCustomers();
        io.printMessage("Orders, products and customers deleted. Admins retained.");
    }
}
