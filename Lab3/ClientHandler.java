import java.io.*;
import java.net.*;

/**
 * MODULE 6 - ClientHandler (one thread per ATM)
 * Constructor takes the triplet (Socket, DataInputStream, DataOutputStream),
 * plus the shared BankStore and FaultInjector.
 *
 * Server-side exactly-once duties:
 *   1. Execute each txnId at most once (BankStore.withdraw does the duplicate check).
 *   2. Remember the response and RESEND it until the ATM sends ACK.
 */
public class ClientHandler extends Thread {
    private final Socket socket;
    private final DataInputStream dis;
    private final DataOutputStream dos;
    private final BankStore store;
    private final FaultInjector faults;

    private String card = null;            // set after successful AUTH
    private String pendingResponse = null;  // response still waiting for an ACK
    private int resends = 0;

    public ClientHandler(Socket socket, DataInputStream dis, DataOutputStream dos,
                         BankStore store, FaultInjector faults) {
        this.socket = socket; this.dis = dis; this.dos = dos;
        this.store = store; this.faults = faults;
    }

    private void log(String s) { System.out.println("[Bank:" + socket.getPort() + "] " + s); }

    private void send(String msg) throws IOException {
        dos.writeUTF(msg);
        dos.flush();
        log("SENT     " + msg);
    }

    @Override
    public void run() {
        try {
            socket.setSoTimeout(Protocol.SERVER_ACK_TIMEOUT_MS);
            while (true) {
                String msg;
                try {
                    msg = dis.readUTF();
                } catch (SocketTimeoutException t) {
                    resendIfWaitingForAck();     // no ACK yet -> resend the response
                    continue;
                }
                log("RECEIVED " + msg);
                if (!handle(msg)) break;
            }
        } catch (EOFException e) {
            log("ATM disconnected");
        } catch (IOException e) {
            log("I/O problem: " + e.getMessage());
        } finally {
            try { socket.close(); } catch (IOException ignored) {}
            log("handler finished");
        }
    }

    private void resendIfWaitingForAck() throws IOException {
        if (pendingResponse == null) return;
        if (resends >= Protocol.MAX_SERVER_RESENDS) {
            log("no ACK after " + resends + " resends - giving up (txn stays in the log)");
            pendingResponse = null;
            return;
        }
        resends++;
        log("no ACK yet -> resending response (try " + resends + ")");
        send(pendingResponse);
    }

    /** @return false when this handler should stop. */
    private boolean handle(String msg) throws IOException {
        String[] p = Protocol.parse(msg);
        switch (p[0]) {
            case Protocol.AUTH:
                if (p.length == 3 && store.verify(p[1], p[2])) { card = p[1]; send(Protocol.AUTH_OK); }
                else { send(Protocol.AUTH_FAIL); }
                return true;

            case Protocol.BALANCE_REQ:
                if (card == null) { send(Protocol.ERROR + ":NOT_AUTHENTICATED"); return true; }
                send(Protocol.join(Protocol.BALANCE_RES, String.valueOf(store.balance(card))));
                return true;

            case Protocol.FAULT:   // test hook
                send(faults.arm(p[1]) ? Protocol.join(Protocol.FAULT_SET, p[1]) : Protocol.ERROR + ":BAD_FAULT");
                return true;

            case Protocol.WITHDRAW:
                return handleWithdraw(p);

            case Protocol.ACK:
                if (p.length == 2) {
                    store.markAcked(p[1]);
                    pendingResponse = null;
                    log("ACK received for " + p[1] + " -> transaction closed");
                }
                return true;

            case Protocol.EXIT:
                send(Protocol.BYE);
                return false;

            default:
                send(Protocol.ERROR + ":UNKNOWN_MESSAGE");
                return true;
        }
    }

    private boolean handleWithdraw(String[] p) throws IOException {
        if (card == null) { send(Protocol.ERROR + ":NOT_AUTHENTICATED"); return true; }
        if (p.length != 3) { send(Protocol.ERROR + ":BAD_WITHDRAW"); return true; }
        String txnId = p[1];
        long amount;
        try { amount = Long.parseLong(p[2]); } catch (NumberFormatException e) { amount = -1; }
        if (amount <= 0) { send(Protocol.ERROR + ":BAD_AMOUNT"); return true; }

        // Process-failure demo 1: crash BEFORE executing -> nothing was changed
        if (faults.consumeCrashBefore()) {
            log("*** SIMULATED CRASH before executing withdrawal ***");
            return false;
        }

        String response = store.withdraw(card, txnId, amount);   // executes ONCE per txnId
        log("withdraw(" + txnId + ", " + amount + ") -> " + response);

        // Process-failure demo 2: crash AFTER executing but BEFORE replying
        if (faults.consumeCrashAfter()) {
            log("*** SIMULATED CRASH after executing, before reply ***");
            return false;
        }

        pendingResponse = response;     // keep until ACK arrives
        resends = 0;
        if (faults.consumeDropResponse()) {
            log("*** SIMULATED LOSS of response message ***");
        } else {
            send(response);
        }
        return true;
    }
}
