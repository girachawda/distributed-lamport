package digt3203.lamport.clock;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Thread-safe Lamport logical clock for one distributed process.
 * Protected by ReentrantLock so all three internal threads (Sender,
 * Receiver/MessageProcessor, InternalEventGenerator) can safely call it
 * concurrently without data races.
 */
public class LamportClock {

    private long clock = 0;
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * Internal event rule: Clock = Clock + 1.
     * @return the new clock value after increment
     */
    public long incrementForInternalEvent() {
        lock.lock();
        try {
            return ++clock;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Send event rule: Clock = Clock + 1, then attach to outgoing message.
     * @return the new clock value to be embedded in the message
     */
    public long incrementForSend() {
        lock.lock();
        try {
            return ++clock;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Receive event rule: Clock = max(localClock, receivedTimestamp) + 1.
     * Callers should capture getCurrentTime() before this call if they need oldClock for logging.
     * @param receivedTimestamp the Lamport timestamp extracted from the incoming message
     * @return the new clock value after the update
     */
    public long updateOnReceive(long receivedTimestamp) {
        lock.lock();
        try {
            clock = Math.max(clock, receivedTimestamp) + 1;
            return clock;
        } finally {
            lock.unlock();
        }
    }

    /**
     * @return current clock value without modifying it
     */
    public long getCurrentTime() {
        lock.lock();
        try {
            return clock;
        } finally {
            lock.unlock();
        }
    }
}
