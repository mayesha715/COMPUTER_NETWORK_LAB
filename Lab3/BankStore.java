import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * MODULE 4 - BankStore  (the bank's database)
 * Holds accounts + TransactionLog and saves BOTH to one file after every
 * withdrawal. That makes "deduct money" and "remember this txn" ONE atomic step,
 * so a crash can never leave money deducted without the txn being remembered.
 *
 * All methods are synchronized: many ClientHandler threads share this object.
 */
public class BankStore {
    private final Map<String, Account> accounts = new HashMap<>();
    private final TransactionLog log = new TransactionLog();
    private final Path file;

    public BankStore(Path file) throws IOException {
        this.file = file;
        if (Files.exists(file)) load();
        else {
            accounts.put("1234567890", new Account("1234567890", "1111", 5000));
            accounts.put("9876543210", new Account("9876543210", "2222", 300));
            save();
        }
    }

    public synchronized boolean verify(String card, String pin) {
        Account a = accounts.get(card);
        return a != null && a.checkPin(pin);
    }

    public synchronized long balance(String card) {
        return accounts.get(card).getBalance();
    }

    /**
     * Non-idempotent operation made safe.
     * Duplicate check + balance check + deduction + log + save happen together.
     * Returns the response string to send to the ATM.
     */
    public synchronized String withdraw(String card, String txnId, long amount) throws IOException {
        String cached = log.getResponse(txnId);
        if (cached != null) return cached;            // DUPLICATE -> no second withdrawal

        Account a = accounts.get(card);
        String response;
        if (a.getBalance() >= amount) {
            a.setBalance(a.getBalance() - amount);
            response = Protocol.join(Protocol.WITHDRAW_OK, txnId, String.valueOf(a.getBalance()));
        } else {
            response = Protocol.join(Protocol.INSUFFICIENT_FUNDS, txnId, String.valueOf(a.getBalance()));
        }
        log.record(txnId, card, response);
        save();                                        // persist balance + log together
        return response;
    }

    public synchronized void markAcked(String txnId) throws IOException {
        log.markAcked(txnId);
        save();
    }

    // ---- persistence ----
    private void save() throws IOException {
        Path tmp = Paths.get(file.toString() + ".tmp");
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(tmp))) {
            for (Account a : accounts.values())
                w.println("ACC|" + a.getCard() + "|" + a.getPin() + "|" + a.getBalance());
            for (TransactionLog.Entry e : log.all())
                w.println("TXN|" + e.txnId + "|" + e.card + "|" + e.acked + "|" + e.response);
        }
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private void load() throws IOException {
        for (String line : Files.readAllLines(file)) {
            String[] p = line.split("\\|", 5);
            if (p[0].equals("ACC")) accounts.put(p[1], new Account(p[1], p[2], Long.parseLong(p[3])));
            else if (p[0].equals("TXN")) log.restore(p[1], p[2], p[4], Boolean.parseBoolean(p[3]));
        }
    }
}
