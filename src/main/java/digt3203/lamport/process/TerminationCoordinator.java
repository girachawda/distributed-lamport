package digt3203.lamport.process;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class TerminationCoordinator {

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

    public int incrementAppSent() {
        return appSentCount.incrementAndGet();
    }

    public int getAppSentCount() {
        return appSentCount.get();
    }

    public void markSendingDone() {
        sendingDone.set(true);
    }

    public boolean isSendingDone() {
        return sendingDone.get();
    }

    // Idempotent: duplicate calls for the same peer are ignored
    public void markTerminateReceived(String peerId) {
        if (receivedFrom.add(peerId)) {
            terminateLatch.countDown();
        }
    }

    public void awaitAllTerminates() throws InterruptedException {
        terminateLatch.await();
    }

    public List<String> getPeerIds()                 { return peerIds; }
    public int          getTerminatesReceivedCount() { return receivedFrom.size(); }
}
