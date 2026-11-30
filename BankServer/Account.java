/** MODULE 2 - Account: one bank account (data only). */
public class Account {
    private final String card;
    private final String pin;
    private long balance;

    public Account(String card, String pin, long balance) {
        this.card = card; this.pin = pin; this.balance = balance;
    }
    public String getCard() { return card; }
    public boolean checkPin(String p) { return pin.equals(p); }
    public String getPin() { return pin; }
    public long getBalance() { return balance; }
    public void setBalance(long b) { this.balance = b; }
}
