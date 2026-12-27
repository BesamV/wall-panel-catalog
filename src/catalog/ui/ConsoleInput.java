package catalog.ui;

import java.util.Scanner;

public class ConsoleInput {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static String readLine(String message) {
        System.out.print(message);
        if (!SCANNER.hasNextLine()) {
            System.out.println();
            System.exit(0);
        }
        return SCANNER.nextLine().trim();
    }

    public static String readText(String message) {
        String text = readLine(message);
        while (text.isEmpty()) {
            text = readLine(message);
        }
        return text;
    }

    public static int readInt(String message, int min, int max) {
        while (true) {
            try {
                int number = Integer.parseInt(readLine(message));
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                System.out.println("That is not a whole number.");
                continue;
            }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    public static double readNumber(String message) {
        while (true) {
            try {
                double number = Double.parseDouble(readLine(message).replace(',', '.'));
                if (Double.isFinite(number)) {
                    return number;
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("That is not a number.");
        }
    }

    public static void waitForEnter() {
        readLine("\nPress Enter to continue...");
    }
}
