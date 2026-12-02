import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * ServerTwoWay.java  (RUN THIS FIRST)
 * Handles the network side only: listen, accept the client, then keep answering
 * requests until the client chooses Exit. The real work is done by RequestHandler.
 */
public class ServerTwoWay {
    public static void main(String[] args) {
        // try-with-resources closes the ServerSocket, Socket and streams automatically
        try (ServerSocket serverSocket = new ServerSocket(ProtocolConstants.PORT)) {
            System.out.println("Server is running at port no: " + ProtocolConstants.PORT);
            System.out.println("Waiting for the client");

            try (Socket socket = serverSocket.accept();
                 DataInputStream input = new DataInputStream(socket.getInputStream());
                 DataOutputStream output = new DataOutputStream(socket.getOutputStream())) {

                System.out.println("Client request is accepted");

                boolean running = true;
                while (running) {
                    String result = RequestHandler.handle(input);   // read request + do the work
                    if (result == null) {
                        running = false;                            // client chose Exit
                    } else {
                        output.writeUTF(result);                    // send the answer back
                        output.flush();
                    }
                }
            }
            System.out.println("Connection closed. Server is shutting down.");
        } catch (EOFException e) {
            System.out.println("Client disconnected without choosing Exit. Server is shutting down.");
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
            System.out.println("Hint: make sure port " + ProtocolConstants.PORT + " is not already used by another program.");
        }
    }
}
