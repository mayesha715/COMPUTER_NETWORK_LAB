import java.io.*;
import java.net.*;
import java.nio.file.Paths;
import java.util.Scanner;

/**
 * MODULE 7 - BankServer (entry point of the server)
 * Loop: accept() -> get streams -> new ClientHandler(...).start()
 * Termination: type "shutdown" in the server console (stops accepting new ATMs).
 */
public class BankServer {
    public static void main(String[] args) throws IOException {
        BankStore store = new BankStore(Paths.get("bank_data.txt"));
        FaultInjector faults = new FaultInjector();
        int port = args.length > 0 ? Integer.parseInt(args[0]) : Protocol.PORT;
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Bank server listening on port " + port
                + "   (type 'shutdown' to stop)");
        System.out.println("Give one of these IP addresses to the ATM device:");
        for (java.util.Enumeration<NetworkInterface> n = NetworkInterface.getNetworkInterfaces(); n.hasMoreElements();) {
            NetworkInterface ni = n.nextElement();
            if (!ni.isUp() || ni.isLoopback()) continue;
            for (java.util.Enumeration<InetAddress> a = ni.getInetAddresses(); a.hasMoreElements();) {
                InetAddress ia = a.nextElement();
                if (ia instanceof Inet4Address) System.out.println("   " + ia.getHostAddress() + "  (" + ni.getDisplayName() + ")");
            }
        }

        Thread console = new Thread(() -> {
            Scanner sc = new Scanner(System.in);
            while (sc.hasNextLine()) {
                if (sc.nextLine().trim().equalsIgnoreCase("shutdown")) {
                    try { serverSocket.close(); } catch (IOException ignored) {}
                    return;
                }
            }
        });
        console.setDaemon(true);
        console.start();

        try {
            while (true) {
                Socket s = serverSocket.accept();
                System.out.println("New ATM connected from port " + s.getPort());
                DataInputStream dis = new DataInputStream(s.getInputStream());
                DataOutputStream dos = new DataOutputStream(s.getOutputStream());
                new ClientHandler(s, dis, dos, store, faults).start();
            }
        } catch (SocketException e) {
            System.out.println("Server shut down.");
        }
    }
}
