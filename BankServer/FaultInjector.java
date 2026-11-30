import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MODULE 5 - FaultInjector (OPTIONAL, developer-only)
 * Not part of the bank protocol and not visible to ATM users.
 * Normally nothing is armed. To demonstrate a failure to the instructor,
 * start the server with a JVM flag, e.g.:
 *     java -Dbank.fault=CRASH_AFTER BankServer
 * Values: DROP_RESPONSE | CRASH_BEFORE | CRASH_AFTER   (fires once, then disarms)
 */
public class FaultInjector {
    private final AtomicBoolean dropResponse = new AtomicBoolean(false);
    private final AtomicBoolean crashBefore = new AtomicBoolean(false);
    private final AtomicBoolean crashAfter = new AtomicBoolean(false);

    public FaultInjector() {
        String f = System.getProperty("bank.fault", "");
        if (f.equals(Protocol.DROP_RESPONSE)) dropResponse.set(true);
        else if (f.equals(Protocol.CRASH_BEFORE)) crashBefore.set(true);
        else if (f.equals(Protocol.CRASH_AFTER)) crashAfter.set(true);
        if (!f.isEmpty()) System.out.println("[developer test mode] fault armed: " + f);
    }
    public boolean consumeDropResponse() { return dropResponse.getAndSet(false); }
    public boolean consumeCrashBefore()  { return crashBefore.getAndSet(false); }
    public boolean consumeCrashAfter()   { return crashAfter.getAndSet(false); }
}
