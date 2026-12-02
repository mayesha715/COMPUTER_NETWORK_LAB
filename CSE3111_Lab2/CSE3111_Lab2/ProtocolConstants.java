/**
 * Protocol.java
 * Shared settings that the client and the server must agree on.
 * Keeping them in one place means we never have to change them in two files.
 */
public class ProtocolConstants {
    public static final String HOST = "localhost";
    public static final int PORT = 5000;

    // The client sends one of these words first, so the server knows what to do.
    public static final String LOWERCASE = "lowercase";
    public static final String PRIME = "prime";
    public static final String PALINDROME = "palindrome";
    public static final String QUIT = "quit";          // tells the server the client is finished

    private ProtocolConstants() {
        // This class only holds constants, so nobody should create an object of it.
    }
}
