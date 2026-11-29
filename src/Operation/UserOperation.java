package operation;

import java.util.*;
import java.io.*;

import model.User;
import model.Customer;
import model.Admin;

import org.json.JSONObject;

public class UserOperation {
    
    private static final UserOperation instance = new UserOperation();

    private UserOperation() {
    }

    public static UserOperation getInstance() {
        return instance;
    }

    public boolean validateUsername(String username) {
        if (username == null) {
    return false;
}
        return username.matches("[a-zA-Z_]{5,}");
    } 

    public boolean validatePassword(String password) {

    if (password == null) {
        return false;
    }

    boolean validLength = password.length() >= 5;

    boolean hasLetter = password.matches("(?s).*[a-zA-Z].*");

    boolean hasDigit = password.matches("(?s).*[0-9].*");

    return validLength && hasLetter && hasDigit;
}

    public String generateUniqueUserId() {

    Random random = new Random();

    Set<String> existingIds = new HashSet<>();

    for (JSONObject json : readAllUsers()) {
        existingIds.add(json.getString("user_id"));
    }

    String newId;

    do {
        StringBuilder userId = new StringBuilder("u_");

        for (int i = 0; i < 10; i++) {
            userId.append(random.nextInt(10));
        }

        newId = userId.toString();

    } while (existingIds.contains(newId));

    return newId;
}

public String encryptPassword(String userPassword) {
    if (userPassword == null) {
        return null;
    }

    String characters =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    Random random = new Random();

    StringBuilder indexStringBuilder = new StringBuilder();

    for (int i = 0; i < userPassword.length() * 2; i++) {
        int index = random.nextInt(characters.length());

        indexStringBuilder.append(characters.charAt(index));
    }

    String randomindexString = indexStringBuilder.toString();

    StringBuilder encrypted = new StringBuilder("^^");

    for (int j = 0; j < userPassword.length(); j++) {
        encrypted.append(randomindexString.charAt(2 * j));
        encrypted.append(randomindexString.charAt(2 * j + 1));
        encrypted.append(userPassword.charAt(j));
    }

    encrypted.append("$$");


    return encrypted.toString();
}

public String decryptPassword(String encryptedPassword) {

    if (encryptedPassword == null
        || encryptedPassword.length() < 4
        || !encryptedPassword.startsWith("^^")
        || !encryptedPassword.endsWith("$$")
        || (encryptedPassword.length() - 4) % 3 != 0) {

        return null;
    }

    StringBuilder decrypted = new StringBuilder();

    for (int i = 4; i < encryptedPassword.length() - 2; i += 3) {
        decrypted.append(encryptedPassword.charAt(i));
    }

    return decrypted.toString();
}

List<JSONObject> readAllUsers() {

    List<JSONObject> users = new ArrayList<>();

    File file = new File("data/users.txt");

    if (!file.exists()) {
        return users;
    }

    try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                new FileInputStream(file), "UTF-8"))) {

        String line;

        while ((line = reader.readLine()) != null) {

            if (line.trim().isEmpty()) {
                continue;
            }

            JSONObject json = new JSONObject(line);

            users.add(json);
        }

    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }

    return users;
}

public boolean checkUsernameExist(String userName) {

    if (userName == null) {
        return false;
    }

    List<JSONObject> users = readAllUsers();

    for (JSONObject json : users) {

        if (userName.equals(json.getString("user_name"))) {
            return true;
        }
    }

    return false;
}

public User login(String userName, String userPassword) {

    if (userName == null || userPassword == null) {
        return null;
    }

    List<JSONObject> users = readAllUsers();

    for (JSONObject json : users) {

        String storedName = json.getString("user_name");

        if (!userName.equals(storedName)) {
            continue;
        }

        String encryptedPassword =
                json.getString("user_password");

        String decryptedPassword =
                decryptPassword(encryptedPassword);

        if (!userPassword.equals(decryptedPassword)) {
            return null;
        }

        String userId = json.getString("user_id");

        String registerTime =
                json.getString("user_register_time");

        String role = json.getString("user_role");

        if (role.equals("customer")) {

            return new Customer(
                userId,
                storedName,
                encryptedPassword,
                registerTime,
                role,
                json.getString("user_email"),
                json.getString("user_mobile")
            );

        } else if (role.equals("admin")) {

            return new Admin(
                userId,
                storedName,
                encryptedPassword,
                registerTime,
                role
            );
        }

        return null;
    }

    return null;
}
}
