package operation;

import java.util.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.json.JSONObject;
import org.json.JSONException;

import model.Customer;
import helper.CustomerListResult;

public class CustomerOperation {

    private static final CustomerOperation instance =
        new CustomerOperation();
    private static final String USER_FILE = "data/users.txt";    
    private final UserOperation userOp =
        UserOperation.getInstance();
    private CustomerOperation() {

    }

    public static CustomerOperation getInstance() {
        return instance;
    }

    public boolean validateEmail(String userEmail) {

    if (userEmail == null) {
        return false;
    }

    return userEmail.matches(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9-]+"
        + "(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z]{2,}"
    );
}

public boolean validateMobile(String userMobile) {

    if (userMobile == null) {
        return false;
    }

    return userMobile.matches("(03|04)[0-9]{8}");
}

public boolean registerCustomer(
        String userName,
        String userPassword,
        String userEmail,
        String userMobile) {

    UserOperation userOp = UserOperation.getInstance();

    if (!userOp.validateUsername(userName)
            || !userOp.validatePassword(userPassword)
            || !validateEmail(userEmail)
            || !validateMobile(userMobile)) {

        return false;
    }

    try {
        if (userOp.checkUsernameExist(userName)) {
            return false;
        }

        String userId = userOp.generateUniqueUserId();

        String encryptedPassword =
                userOp.encryptPassword(userPassword);

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                    "dd-MM-yyyy_HH:mm:ss"
                );

        String registerTime =
                LocalDateTime.now().format(formatter);

        Customer customer = new Customer(
                userId,
                userName,
                encryptedPassword,
                registerTime,
                "customer",
                userEmail,
                userMobile
        );

        File folder = new File("data");

        if (!folder.exists() && !folder.mkdirs()) {
            return false;
        }

        File file = new File("data/users.txt");

        JSONObject json = new JSONObject();

        json.put("user_id", customer.getUserId());
        json.put("user_name", customer.getUserName());
        json.put("user_password", customer.getUserPassword());
        json.put("user_register_time",
                customer.getUserRegisterTime());
        json.put("user_role", customer.getUserRole());
        json.put("user_email", customer.getUserEmail());
        json.put("user_mobile", customer.getUserMobile());

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                    new FileOutputStream(file, true),
                    "UTF-8"
                ))) {

            if (file.length() > 0) {
                writer.newLine();
            }

            writer.write(json.toString());
            writer.newLine();
        }

        return true;

    } catch (IOException | UncheckedIOException e) {
        return false;
    }
}

private void writeAllUsers(List<JSONObject> users)
        throws IOException {

    try (BufferedWriter writer = new BufferedWriter(
            new OutputStreamWriter(
                new FileOutputStream(USER_FILE, false),
                "UTF-8"
            ))) {

        for (JSONObject json : users) {
            writer.write(json.toString());
            writer.newLine();
        }
    }
}
public boolean updateProfile(
        String attributeName,
        String value,
        Customer customerObject) {

    if (attributeName == null
            || value == null
            || customerObject == null) {
        return false;
    }

    try {
        List<JSONObject> users = userOp.readAllUsers();

        for (JSONObject json : users) {

            if (!customerObject.getUserId().equals(
                    json.getString("user_id"))
                    || !"customer".equals(
                    json.getString("user_role"))) {
                continue;
            }

            String newValue = value;

            // Validate attribute
            switch (attributeName) {

                case "user_name":

                    if (!userOp.validateUsername(value)) {
                        return false;
                    }

                    if (!value.equals(
                            json.getString("user_name"))
                            && userOp.checkUsernameExist(value)) {
                        return false;
                    }

                    break;

                case "user_password":

                    if (!userOp.validatePassword(value)) {
                        return false;
                    }

                    newValue = userOp.encryptPassword(value);
                    break;

                case "user_email":

                    if (!validateEmail(value)) {
                        return false;
                    }

                    break;

                case "user_mobile":

                    if (!validateMobile(value)) {
                        return false;
                    }

                    break;

                default:
                    return false;
            }

            // Update JSON data
            json.put(attributeName, newValue);

            // Save changes to file
            writeAllUsers(users);

            // Update current Customer object
            switch (attributeName) {

                case "user_name":
                    customerObject.setUserName(newValue);
                    break;

                case "user_password":
                    customerObject.setUserPassword(newValue);
                    break;

                case "user_email":
                    customerObject.setUserEmail(newValue);
                    break;

                case "user_mobile":
                    customerObject.setUserMobile(newValue);
                    break;
            }

            return true;
        }

        return false;

    } catch (IOException | UncheckedIOException
            | JSONException e) {
        return false;
    }
}

public boolean deleteCustomer(String customerId) {

    if (customerId == null) {
        return false;
    }

    try {
        List<JSONObject> users = userOp.readAllUsers();

        boolean removed = users.removeIf(json ->
            customerId.equals(json.getString("user_id"))
            && "customer".equals(json.getString("user_role"))
        );

        if (!removed) {
            return false;
        }

        writeAllUsers(users);

        return true;

    } catch (IOException | UncheckedIOException
            | JSONException e) {
        return false;
    }
}

public void deleteAllCustomers() {

    try {
        List<JSONObject> users = userOp.readAllUsers();

        users.removeIf(json ->
            "customer".equals(json.getString("user_role"))
        );

        writeAllUsers(users);

    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
private Customer jsonToCustomer(JSONObject json) {

    return new Customer(
        json.getString("user_id"),
        json.getString("user_name"),
        json.getString("user_password"),
        json.getString("user_register_time"),
        json.getString("user_role"),
        json.getString("user_email"),
        json.getString("user_mobile")
    );
}
public CustomerListResult getCustomerList(int pageNumber) {

    List<Customer> customers = new ArrayList<>();

    // Step 1: Read all users
    List<JSONObject> users = userOp.readAllUsers();

    // Step 2: Filter customers
    for (JSONObject json : users) {

        if ("customer".equals(
                json.getString("user_role"))) {

            customers.add(jsonToCustomer(json));
        }
    }

    // Step 3: Calculate total pages
    int pageSize = 10;

    int totalPages = (int) Math.ceil(
        customers.size() / (double) pageSize
    );

    // Step 4: Handle empty list
    if (customers.isEmpty()) {

        return new CustomerListResult(
            new ArrayList<>(),
            0,
            0
        );
    }

    // Step 5: Handle invalid page number
    if (pageNumber < 1) {
        pageNumber = 1;
    }

    if (pageNumber > totalPages) {
        pageNumber = totalPages;
    }

    // Step 6: Calculate indexes
    int startIndex = (pageNumber - 1) * pageSize;

    int endIndex = Math.min(
        startIndex + pageSize,
        customers.size()
    );

    // Step 7: Extract requested page
    List<Customer> pageCustomers = new ArrayList<>(
        customers.subList(startIndex, endIndex)
    );

    // Step 8: Return result
    return new CustomerListResult(
        pageCustomers,
        pageNumber,
        totalPages
    );
}
}
