import java.io.*;
import java.net.*;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * MODULE 8 - ATMConnection (client-side protocol engine)
 * All the exactly-once logic of the ATM lives here:
 *   - unique txnId per withdrawal, REUSED on every retry
 *   - timeout -> retransmit the same request
 *   - connection died (server crash) -> reconnect, re-authenticate, retransmit
 *   - always ACK a response (and re-ACK stale duplicates)
 */
public class ATMConnection implements Closeable {
    private final String host;
    private final int port;
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;
    private String card, pin;

    // Optional developer test switches (JVM flag -Datm.fault=DROP_REQUEST or DROP_ACK).
    // Not visible to users. Each fires once.
    private boolean dropNextRequest = "DROP_REQUEST".equals(System.getProperty("atm.fault"));
    private boolean dropNextAck = "DROP_ACK".equals(System.getProperty("atm.fault"));
    // Protocol trace is hidden from users; show it with -Dtrace=true
    private static final boolean TRACE = Boolean.getBoolean("trace");

    public ATMConnection(String host, int port) { this.host = host; this.port = port; }

    private void log(String s) { if (TRACE) System.out.println("   [ATM] " + s); }

    private void connect() throws IOException {
        socket = new Socket(host, port);
        socket.setSoTimeout(Protocol.CLIENT_TIMEOUT_MS);
        dis = new DataInputStream(socket.getInputStream());
        dos = new DataOutputStream(socket.getOutputStream());
    }

    private void send(String m) throws IOException { dos.writeUTF(m); dos.flush(); log("SENT     " + m); }

    private String readReply(Predicate<String[]> wanted) throws IOException {
        while (true) {
            String m = dis.readUTF();
            String[] p = Protocol.parse(m);
            if (wanted.test(p)) { log("RECEIVED " + m); return m; }
            if (Protocol.isWithdrawReply(p[0]) && p.length > 1) {   // stale duplicate response
                log("RECEIVED " + m + "  (duplicate of an old txn -> just ACK it)");
                sendAck(p[1]);
            } else {
                log("RECEIVED " + m + "  (unexpected here - ignored)");
            }
        }
    }

    private void sendAck(String txnId) throws IOException {
        if (dropNextAck) { dropNextAck = false; log("*** SIMULATED LOSS of ACK for " + txnId + " ***"); return; }
        send(Protocol.join(Protocol.ACK, txnId));
    }

    // ---------- public operations ----------
    public boolean authenticate(String card, String pin) throws IOException {
        this.card = card; this.pin = pin;
        if (socket == null) connect();
        send(Protocol.join(Protocol.AUTH, card, pin));
        String r = readReply(p -> p[0].equals(Protocol.AUTH_OK) || p[0].equals(Protocol.AUTH_FAIL));
        return r.equals(Protocol.AUTH_OK);
    }

    public long balance() throws IOException {
        send(Protocol.BALANCE_REQ);
        String r = readReply(p -> p[0].equals(Protocol.BALANCE_RES));
        return Long.parseLong(Protocol.parse(r)[1]);
    }

    /** Exactly-once withdrawal. Returns the bank's final response message. */
    public String withdraw(long amount) throws IOException {
        String txnId = UUID.randomUUID().toString().substring(0, 8);   // created ONCE
        String request = Protocol.join(Protocol.WITHDRAW, txnId, String.valueOf(amount));
        log("new transaction id = " + txnId);

        for (int attempt = 1; attempt <= Protocol.MAX_CLIENT_RETRIES; attempt++) {
            try {
                if (dropNextRequest) {
                    dropNextRequest = false;
                    log("*** SIMULATED LOSS of request " + request + " ***");
                } else {
                    send(request);
                }
                String reply = readReply(p -> Protocol.isWithdrawReply(p[0])
                        && p.length > 1 && p[1].equals(txnId));
                sendAck(txnId);
                return reply;
            } catch (SocketTimeoutException t) {
                log("timeout (attempt " + attempt + ") -> retransmit SAME txn " + txnId);
            } catch (IOException e) {
                log("connection lost (" + e.getClass().getSimpleName() + ") -> reconnecting");
                reconnect();
            }
        }
        throw new IOException("Gave up after " + Protocol.MAX_CLIENT_RETRIES + " attempts");
    }

    private void reconnect() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        try {
            Thread.sleep(500);
            connect();
            send(Protocol.join(Protocol.AUTH, card, pin));
            readReply(p -> p[0].equals(Protocol.AUTH_OK) || p[0].equals(Protocol.AUTH_FAIL));
            log("reconnected and re-authenticated");
        } catch (Exception e) {
            log("reconnect failed: " + e.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        try {
            send(Protocol.EXIT);
            readReply(p -> p[0].equals(Protocol.BYE));
        } catch (IOException ignored) {}
        if (socket != null) socket.close();
    }
}
