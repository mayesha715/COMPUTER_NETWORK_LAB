import java.io.IOException;
import java.util.Scanner;

/**
 * MODULE 9 - ATMClient (user interface / entry point of the client)
 * The user only sees: Balance, Withdraw, Exit.
 * Retries, duplicates and crashes are handled silently inside ATMConnection.
 * Termination: choose 0 (sends "Exit"), the bank replies BYE, socket closes.
 */
public class ATMClient {
    public static void main(String[] args) throws Exception {
        Scanner in = new Scanner(System.in);
        // Server address: "host", "host port" or "host:port" (port defaults to 6000)
        String host;
        int port = Protocol.PORT;
        if (args.length > 0) host = args[0];
        else {
            System.out.print("Bank server address (IP or host[:port]) [localhost]: ");
            host = in.nextLine().trim();
            if (host.isEmpty()) host = "localhost";
        }
        if (host.contains(":")) {
            String[] hp = host.split(":");
            host = hp[0];
            port = Integer.parseInt(hp[1]);
        } else if (args.length > 1) {
            port = Integer.parseInt(args[1]);
        }

        try (ATMConnection atm = new ATMConnection(host, port)) {
            System.out.print("Card number: "); String card = in.nextLine().trim();
            System.out.print("PIN: ");         String pin = in.nextLine().trim();
            if (!atm.authenticate(card, pin)) { System.out.println("Invalid card or PIN."); return; }
            System.out.println("Welcome!");

            while (true) {
                System.out.println("\n1) Check balance");
                System.out.println("2) Withdraw");
                System.out.println("0) Exit");
                System.out.print("Choice: ");
                String c = in.nextLine().trim();
                if (c.equals("0")) break;
                try {
                    if (c.equals("1")) {
                        System.out.println("Your balance is " + atm.balance());
                    } else if (c.equals("2")) {
                        System.out.print("Amount: ");
                        long amount;
                        try { amount = Long.parseLong(in.nextLine().trim()); }
                        catch (NumberFormatException e) { System.out.println("Invalid amount."); continue; }
                        if (amount <= 0) { System.out.println("Invalid amount."); continue; }
                        String[] p = Protocol.parse(atm.withdraw(amount));
                        if (p[0].equals(Protocol.WITHDRAW_OK))
                            System.out.println("Please take your cash. New balance: " + p[2]);
                        else
                            System.out.println("Insufficient funds. Your balance is " + p[2]);
                    } else {
                        System.out.println("Invalid choice.");
                    }
                } catch (IOException e) {
                    System.out.println("Service temporarily unavailable. Please try again.");
                }
            }
        }
        System.out.println("Goodbye.");
    }
}
