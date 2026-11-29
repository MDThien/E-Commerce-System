package operation;

import model.Admin;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminOperation {

    private static final AdminOperation instance =
        new AdminOperation();

    private AdminOperation() {

    }

    public static AdminOperation getInstance() {
        return instance;
    }

    public void registerAdmin() {

    UserOperation userOp = UserOperation.getInstance();

    String userName = "admin";
    String userPassword = "Admin123";

    // Step 1: Check existing username
    if (userOp.checkUsernameExist(userName)) {
        return;
    }

    String userId = userOp.generateUniqueUserId();

    String encryptedPassword =
        userOp.encryptPassword(userPassword);

    DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss");

    String registerTime =
        LocalDateTime.now().format(formatter);

    Admin admin = new Admin(
        userId,
        userName,
        encryptedPassword,
        registerTime,
        "admin"
    );

    File folder = new File("data");

    if (!folder.exists() && !folder.mkdirs()) {
        throw new IllegalStateException(
            "Cannot create data folder"
        );
    }

    File file = new File("data/users.txt");

    try (BufferedWriter writer = new BufferedWriter(
            new OutputStreamWriter(
                new FileOutputStream(file, true), "UTF-8"))) {

        if (file.length() > 0) {
            writer.newLine();
        }

        writer.write(admin.toString());
        writer.newLine();

    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}
}
