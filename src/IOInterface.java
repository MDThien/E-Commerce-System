import Model.User;
import java.util.Scanner;
import java.util.Arrays;
import java.util.List;

import org.json.JSONObject;
import org.json.JSONException;

public class IOInterface {

    private static final IOInterface instance =
        new IOInterface();

    private final Scanner scanner =
        new Scanner(System.in);

    private IOInterface() {
    }

    public static IOInterface getInstance() {
        return instance;
    }

    public String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    public String[] getUserInput(
        String message,
        int numOfArgs) {

    System.out.print(message);

    String input = scanner.nextLine().trim();

    String[] args;

    if (input.isEmpty()) {
        args = new String[0];
    } else {
        args = input.split("\\s+");
    }

    String[] result = new String[numOfArgs];

    Arrays.fill(result, "");

    for (int i = 0;
         i < Math.min(args.length, numOfArgs);
         i++) {

        result[i] = args[i];
    }

    return result;
}

public void mainMenu() {

    System.out.println("\n==========================");
    System.out.println("    E-COMMERCE SYSTEM");
    System.out.println("==========================");

    System.out.println("1. Login");
    System.out.println("2. Register");
    System.out.println("3. Quit");

    System.out.println("==========================");
}

public void adminMenu() {

    System.out.println("\n==========================");
    System.out.println("        ADMIN MENU");
    System.out.println("==========================");

    System.out.println("1. Show products");
    System.out.println("2. Add customers");
    System.out.println("3. Show customers");
    System.out.println("4. Show orders");
    System.out.println("5. Generate test data");
    System.out.println("6. Generate all statistical figures");
    System.out.println("7. Delete all data");
    System.out.println("8. Logout");

    System.out.println("==========================");
}

public void customerMenu() {

    System.out.println("\n==========================");
    System.out.println("       CUSTOMER MENU");
    System.out.println("==========================");

    System.out.println("1. Show profile");
    System.out.println("2. Update profile");
    System.out.println("3. Show products");
    System.out.println("4. Show history orders");
    System.out.println("5. Generate all consumption figures");
    System.out.println("6. Logout");

    System.out.println("==========================");
}

public void printMessage(String message) {

    System.out.println(message);
}

public void printErrorMessage(
        String errorSource,
        String errorMessage) {

    System.out.println(
        "[ERROR] " + errorSource
        + ": " + errorMessage
    );
}

public void printObject(Object targetObject) {

    if (targetObject == null) {
        printMessage("No data found.");
        return;
    }

    if (targetObject instanceof User) {

        try {
            JSONObject json =
                new JSONObject(targetObject.toString());

            json.remove("user_password");

            System.out.println(json.toString());

        } catch (JSONException e) {
            printErrorMessage(
                "printObject", "Invalid user data"
            );
        }

    } else {

        System.out.println(targetObject.toString());
    }
}

public void showList(
        String userRole,
        String listType,
        List<?> objectList,
        int pageNumber,
        int totalPages) {

    System.out.println("\n==========================");
    System.out.println(listType.toUpperCase() + " LIST");
    System.out.println("==========================");

    if (objectList == null || objectList.isEmpty()) {

        printMessage("No data found.");
        return;
    }

    int rowNumber = Math.max(0, pageNumber - 1) * 10 + 1;

    for (Object object : objectList) {

        System.out.print(rowNumber + ". ");

        printObject(object);

        rowNumber++;
    }

    System.out.println("--------------------------");

    System.out.println(
        "Page " + pageNumber + " / " + totalPages
    );

    System.out.println("==========================");
}
}
