import java.io.DataInputStream;
import java.io.IOException;

/**
 * RequestHandler.java
 * Server-side module: reads ONE request from the client, does the work,
 * prints it on the server console and returns the answer text.
 * Returns null when the client asks to quit.
 * (Sending the answer back is done by ServerTwoWay.)
 */
public class RequestHandler {

    public static String handle(DataInputStream input) throws IOException {
        // The client always sends the operation name first.
        String operation = input.readUTF();
        String result;

        if (operation.equals(ProtocolConstants.LOWERCASE)) {
            String received = input.readUTF();
            result = TextConverter.toLowerCase(received);
            System.out.println("Requested operation: lowercase");
            System.out.println("Received text: " + received);
            System.out.println("Converted text: " + result);

        } else if (operation.equals(ProtocolConstants.PRIME)) {
            int number = input.readInt();
            if (NumberChecker.isPrime(number)) {
                result = number + " is a prime number.";
            } else {
                result = number + " is not a prime number.";
            }
            System.out.println("Received number: " + number);
            System.out.println("Requested operation: prime");
            System.out.println("Result: " + result);

        } else if (operation.equals(ProtocolConstants.PALINDROME)) {
            int number = input.readInt();
            if (NumberChecker.isPalindrome(number)) {
                result = number + " is a palindrome.";
            } else {
                result = number + " is not a palindrome.";
            }
            System.out.println("Received number: " + number);
            System.out.println("Requested operation: palindrome");
            System.out.println("Result: " + result);

        } else if (operation.equals(ProtocolConstants.QUIT)) {
            System.out.println("Client chose to quit.");
            result = null;

        } else {
            result = "Invalid operation \"" + operation + "\".";
            System.out.println(result);
        }
        return result;
    }

    private RequestHandler() {
    }
}
