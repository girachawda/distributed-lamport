package digt3203.lamport.process;

import digt3203.lamport.clock.LamportClock;
import digt3203.lamport.observer.EventManager;
import digt3203.lamport.observer.EventType;
import digt3203.lamport.observer.LogEvent;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Periodically generates internal events, incrementing the Lamport clock each time.
 * An internal event represents local computation (e.g., preparing a payload value).
 * It does not produce a network message.
 *
 * Runs until interrupted during process shutdown.
 */
public class InternalEventGenerator extends Thread {

    private final String        processId;
    private final LamportClock  clock;
    private final EventManager  eventManager;
    private final int           minDelayMs;
    private final int           maxDelayMs;
    private final AtomicInteger payloadCounter = new AtomicInteger(0);
    private final Random        random = new Random();

    public InternalEventGenerator(String processId, LamportClock clock,
                                   EventManager eventManager,
                                   int minDelayMs, int maxDelayMs) {
        super("InternalEventGenerator-" + processId);
        setDaemon(true);
        this.processId   = processId;
        this.clock       = clock;
        this.eventManager = eventManager;
        this.minDelayMs  = minDelayMs;
        this.maxDelayMs  = maxDelayMs;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(nextDelay());

                long before  = clock.getCurrentTime();
                long after   = clock.incrementForInternalEvent();
                // Payload simulates a local computation step (e.g., updating a variable)
                int  localVal = payloadCounter.incrementAndGet();
                String payload = "local_computation_" + localVal + "_by_" + processId;

                eventManager.publish(new LogEvent(
                        processId, EventType.INTERNAL,
                        before, after,
                        null, null, LogEvent.NO_RECEIVED_TIMESTAMP, payload));

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private int nextDelay() {
        return minDelayMs + random.nextInt(maxDelayMs - minDelayMs + 1);
    }
}
