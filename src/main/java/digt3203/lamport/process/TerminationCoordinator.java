package digt3203.lamport.process;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tracks the two-phase termination handshake for one distributed process.
 * Phase 1: process sends 100 APPLICATION messages then sends TERMINATE to all peers.
 * Phase 2: process waits to receive TERMINATE from all peers before exiting.
 *
 * Thread-safe: all state updates use atomic types or ConcurrentHashMap.
 */
public class TerminationCoordinator {

    /** Maximum number of APPLICATION messages this process will send. */
    public static final int MAX_APP_MESSAGES = 100;

    private final AtomicInteger  appSentCount   = new AtomicInteger(0);
    private final AtomicBoolean  sendingDone    = new AtomicBoolean(false);
    private final Set<String>    receivedFrom   = ConcurrentHashMap.newKeySet();
    private final CountDownLatch terminateLatch;
    private final List<String>   peerIds;

    public TerminationCoordinator(List<String> peerIds) {
        this.peerIds        = peerIds;
        this.terminateLatch = new CountDownLatch(peerIds.size());
    }

    /**
     * Increments the application-message counter.
     * @return the new count (1-based). When this equals MAX_APP_MESSAGES the caller
     *         should send TERMINATE messages and call markSendingDone().
     */
    public int incrementAppSent() {
        return appSentCount.incrementAndGet();
    }

    /** Returns the current application-message count without modifying it. */
    public int getAppSentCount() {
        return appSentCount.get();
    }

    /** Signals that this process has finished sending APPLICATION messages. */
    public void markSendingDone() {
        sendingDone.set(true);
    }

    /** @return true once the process has sent its 100th APPLICATION message */
    public boolean isSendingDone() {
        return sendingDone.get();
    }

    /**
     * Records receipt of a TERMINATE message from the given peer.
     * Idempotent: duplicate calls for the same peer are ignored.
     */
    public void markTerminateReceived(String peerId) {
        if (receivedFrom.add(peerId)) {
            terminateLatch.countDown();
        }
    }

    /**
     * Blocks until TERMINATE messages have been received from all peers.
     * Called by the main thread during shutdown.
     */
    public void awaitAllTerminates() throws InterruptedException {
        terminateLatch.await();
    }

    public List<String> getPeerIds()                 { return peerIds; }
    public int          getTerminatesReceivedCount() { return receivedFrom.size(); }
}
