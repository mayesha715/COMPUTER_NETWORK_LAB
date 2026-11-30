import java.util.*;

/**
 * MODULE 3 - TransactionLog  (the heart of exactly-once)
 * Remembers every withdrawal the bank has already executed:
 *     transactionId -> the response we sent (so we can resend it)
 * If the same transactionId arrives again, we do NOT withdraw again.
 */
public class TransactionLog {
    public static class Entry {
        public final String txnId, card, response;
        public boolean acked;
        public Entry(String txnId, String card, String response, boolean acked) {
            this.txnId = txnId; this.card = card; this.response = response; this.acked = acked;
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    public synchronized String getResponse(String txnId) {
        Entry e = entries.get(txnId);
        return e == null ? null : e.response;
    }
    public synchronized void record(String txnId, String card, String response) {
        entries.put(txnId, new Entry(txnId, card, response, false));
    }
    public synchronized void restore(String txnId, String card, String response, boolean acked) {
        entries.put(txnId, new Entry(txnId, card, response, acked));
    }
    public synchronized void markAcked(String txnId) {
        Entry e = entries.get(txnId);
        if (e != null) e.acked = true;
    }
    public synchronized List<Entry> all() { return new ArrayList<>(entries.values()); }
}
