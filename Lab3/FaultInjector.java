import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MODULE 5 - FaultInjector (server side)
 * Lets us DEMONSTRATE failures to the instructor. Each fault fires once, then disarms.
 */
public class FaultInjector {
    private final AtomicBoolean dropResponse = new AtomicBoolean(false);
    private final AtomicBoolean crashBefore = new AtomicBoolean(false);
    private final AtomicBoolean crashAfter = new AtomicBoolean(false);

    public boolean arm(String type) {
        switch (type) {
            case Protocol.DROP_RESPONSE: dropResponse.set(true); return true;
            case Protocol.CRASH_BEFORE:  crashBefore.set(true);  return true;
            case Protocol.CRASH_AFTER:   crashAfter.set(true);   return true;
            default: return false;
        }
    }
    public boolean consumeDropResponse() { return dropResponse.getAndSet(false); }
    public boolean consumeCrashBefore()  { return crashBefore.getAndSet(false); }
    public boolean consumeCrashAfter()   { return crashAfter.getAndSet(false); }
}
