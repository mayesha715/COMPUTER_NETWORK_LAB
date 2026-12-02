import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;

/**
 * ClientMenu.java
 * Client-side module: everything that talks to the USER (menus and keyboard input).
 * It keeps asking until the user gives a valid answer.
 * If the keyboard input ends (Ctrl+Z / Ctrl+D), it throws EOFException.
 */
public class ClientMenu {
    private final BufferedReader keyboard;

    public ClientMenu(BufferedReader keyboard) {
        this.keyboard = keyboard;
    }

    /** Shows the main menu. Returns "1" (lowercase), "2" (number check) or "3" (exit). */
    public String readMainChoice() throws IOException {
        while (true) {
            System.out.println();
            System.out.println("========== MENU ==========");
            System.out.println("1. Capital letter to small letter conversion");
            System.out.println("2. Prime / Palindrome check");
            System.out.println("3. Exit");
            System.out.print("Enter your choice (1, 2 or 3): ");
            String choice = readLine().trim();
            if (choice.equals("1") || choice.equals("2") || choice.equals("3")) {
                return choice;
            }
            System.out.println("Invalid choice. Please type 1, 2 or 3.");
        }
    }

    /**
     * Shows the number-check menu.
     * Returns Protocol.PRIME, Protocol.PALINDROME, or null if the user wants to go back.
     */
    public String readNumberOperation() throws IOException {
        while (true) {
            System.out.println();
            System.out.println("---- Number check ----");
            System.out.println("1. Check prime");
            System.out.println("2. Check palindrome");
            System.out.println("3. Back to main menu");
            System.out.print("Enter your choice (1, 2 or 3): ");
            String choice = readLine().trim();
            if (choice.equals("1")) {
                return ProtocolConstants.PRIME;
            }
            if (choice.equals("2")) {
                return ProtocolConstants.PALINDROME;
            }
            if (choice.equals("3")) {
                return null;
            }
            System.out.println("Invalid choice. Please type 1, 2 or 3.");
        }
    }

    /** Asks for a line of text. */
    public String readText() throws IOException {
        System.out.print("Enter a line of text: ");
        return readLine();
    }

    /** Asks for an integer until the user types a valid one. */
    public int readInteger() throws IOException {
        while (true) {
            System.out.print("Enter an integer: ");
            String line = readLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer. Please enter a whole number such as 7 or -5.");
            }
        }
    }

    /** Reads one line from the keyboard; throws EOFException if there is no more input. */
    private String readLine() throws IOException {
        String line = keyboard.readLine();
        if (line == null) {
            throw new EOFException("No more input");
        }
        return line;
    }
}
