import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ConnectException;
import java.net.Socket;

/**
 * ClientTwoWay.java  (RUN THIS SECOND, after the server is running)
 * Handles the network side: connect, then send requests and receive answers
 * until the user chooses Exit. The menus and keyboard input are handled by ClientMenu.
 */
public class ClientTwoWay {
    public static void main(String[] args) {
        try (Socket socket = new Socket(ProtocolConstants.HOST, ProtocolConstants.PORT);
             DataOutputStream output = new DataOutputStream(socket.getOutputStream());
             DataInputStream input = new DataInputStream(socket.getInputStream());
             BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in))) {

            System.out.println("Connected to server at " + ProtocolConstants.HOST + ":" + ProtocolConstants.PORT);
            ClientMenu menu = new ClientMenu(keyboard);

            boolean running = true;
            while (running) {
                String choice = menu.readMainChoice();

                if (choice.equals("1")) {
                    // Option 1: lowercase conversion
                    String text = menu.readText();

                    output.writeUTF(ProtocolConstants.LOWERCASE);   // 1st: what we want
                    output.writeUTF(text);                 // 2nd: the data
                    output.flush();

                    String response = input.readUTF();     // wait for the server's answer
                    System.out.println("Original text: " + text);
                    System.out.println("Server response: " + response);

                } else if (choice.equals("2")) {
                    // Option 2: prime or palindrome
                    String operation = menu.readNumberOperation();
                    if (operation != null) {               // null means "Back to main menu"
                        int number = menu.readInteger();

                        output.writeUTF(operation);        // 1st: what we want
                        output.writeInt(number);           // 2nd: the data
                        output.flush();

                        String response = input.readUTF();
                        System.out.println("Server response: " + response);
                    }

                } else {
                    // Option 3: tell the server we are done, then stop the loop
                    output.writeUTF(ProtocolConstants.QUIT);
                    output.flush();
                    System.out.println("Goodbye! Client is shutting down.");
                    running = false;
                }
            }
        } catch (ConnectException e) {
            System.out.println("Could not connect. Start ServerTwoWay first, then run the client.");
        } catch (EOFException e) {
            System.out.println("No input received (or the connection was closed). Exiting.");
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}
