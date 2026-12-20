package citylink;

import java.util.Scanner;

// Small helper methods to read and check what the user types.
public class Input {
    private static final Scanner scanner = new Scanner(System.in);
    private static boolean ended = false;

    public static boolean hasEnded() { return ended; }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            ended = true;
            return "";
        }
        return scanner.nextLine().trim();
    }

    // Read a whole number between min and max. Asks again if the input is wrong.
    public static int readInt(String prompt, int min, int max) {
        while (true) {
            String text = readLine(prompt);
            if (ended) {
                return min;
            }
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    // Read a distance that is greater than 0. Returns -1 if the input has ended.
    public static double readPositiveDouble(String prompt) {
        while (true) {
            String text = readLine(prompt);
            if (ended) {
                return -1;
            }
            try {
                double value = Double.parseDouble(text);
                if (value > 0 && !Double.isInfinite(value) && !Double.isNaN(value)) {
                    return value;
                }
                System.out.println("The distance must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static boolean askYesNo(String question) {
        while (true) {
            String text = readLine(question + " (yes/no): ");
            if (ended) {
                return false;
            }
            if (text.equalsIgnoreCase("yes") || text.equalsIgnoreCase("y")) {
                return true;
            }
            if (text.equalsIgnoreCase("no") || text.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Please type yes or no.");
        }
    }

    // Ask for a location name. Returns its graph index, or -1 if the user cancels.
    public static int askLocation(City city, String prompt) {
        while (true) {
            String text = readLine(prompt + " (? = list, Enter = cancel): ");
            if (ended || text.isEmpty()) {
                return -1;
            }
            if (text.equals("?")) {
                city.printLocationList();
                continue;
            }
            int index = city.find(text);
            if (index < 0) {
                System.out.println("Location not found. Try again.");
            } else {
                return index;
            }
        }
    }
}
