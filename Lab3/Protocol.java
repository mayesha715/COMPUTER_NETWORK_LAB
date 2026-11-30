/**
 * MODULE 1 - Protocol
 * The "vocabulary" shared by ATM and Bank: message names, port, timeouts.
 * Every message is a text line:  TYPE:field1:field2
 */
public final class Protocol {
    private Protocol() {}

    public static final int PORT = 6000;
    public static final String SEP = ":";

    // ATM -> Bank
    public static final String AUTH = "AUTH";                 // AUTH:<card>:<pin>
    public static final String BALANCE_REQ = "BALANCE_REQ";   // BALANCE_REQ
    public static final String WITHDRAW = "WITHDRAW";         // WITHDRAW:<txnId>:<amount>
    public static final String ACK = "ACK";                   // ACK:<txnId>
    public static final String EXIT = "Exit";                 // Exit
    public static final String FAULT = "FAULT";               // FAULT:<type>  (test hook only)

    // Bank -> ATM
    public static final String AUTH_OK = "AUTH_OK";
    public static final String AUTH_FAIL = "AUTH_FAIL";
    public static final String BALANCE_RES = "BALANCE_RES";   // BALANCE_RES:<amount>
    public static final String WITHDRAW_OK = "WITHDRAW_OK";   // WITHDRAW_OK:<txnId>:<newBalance>
    public static final String INSUFFICIENT_FUNDS = "INSUFFICIENT_FUNDS"; // INSUFFICIENT_FUNDS:<txnId>:<balance>
    public static final String BYE = "BYE";
    public static final String ERROR = "ERROR";
    public static final String FAULT_SET = "FAULT_SET";

    // Fault types (used to DEMONSTRATE failures)
    public static final String DROP_RESPONSE = "DROP_RESPONSE";
    public static final String CRASH_BEFORE = "CRASH_BEFORE"; // crash before the withdrawal is executed
    public static final String CRASH_AFTER = "CRASH_AFTER";   // crash after executing, before replying

    // Timing / retry settings
    public static final int CLIENT_TIMEOUT_MS = 2000;   // ATM waits this long for a reply
    public static final int MAX_CLIENT_RETRIES = 5;
    public static final int SERVER_ACK_TIMEOUT_MS = 2000; // Bank waits this long for an ACK
    public static final int MAX_SERVER_RESENDS = 3;

    public static String join(String... parts) { return String.join(SEP, parts); }
    public static String[] parse(String msg) { return msg.split(SEP, -1); }
    public static boolean isWithdrawReply(String type) {
        return WITHDRAW_OK.equals(type) || INSUFFICIENT_FUNDS.equals(type);
    }
}
