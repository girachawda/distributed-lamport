package digt3203.lamport.process;

import digt3203.lamport.clock.LamportClock;
import digt3203.lamport.communication.Message;
import digt3203.lamport.communication.MessageSerializer;
import digt3203.lamport.communication.MessageType;
import digt3203.lamport.observer.EventManager;
import digt3203.lamport.observer.EventType;
import digt3203.lamport.observer.LogEvent;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class MessageProcessor extends Thread {

    static final String POISON_PILL = "__SHUTDOWN__";

    private static final long POLL_TIMEOUT_MS = 200;

    private final String                 processId;
    private final LamportClock           clock;
    private final EventManager           eventManager;
    private final TerminationCoordinator coordinator;
    private final BlockingQueue<String>  incomingQueue;

    public MessageProcessor(String processId, LamportClock clock,
                             EventManager eventManager,
                             TerminationCoordinator coordinator,
                             BlockingQueue<String> incomingQueue) {
        super("MessageProcessor-" + processId);
        setDaemon(false);
        this.processId     = processId;
        this.clock         = clock;
        this.eventManager  = eventManager;
        this.coordinator   = coordinator;
        this.incomingQueue = incomingQueue;
    }

    @Override
    public void run() {
        while (true) {
            try {
                String raw = incomingQueue.poll(POLL_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                if (raw == null) continue;
                if (POISON_PILL.equals(raw)) break;
                processSafely(raw, "MessageProcessor error");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        // Drain any messages that arrived before the poison pill was processed
        String raw;
        while ((raw = incomingQueue.poll()) != null) {
            if (!POISON_PILL.equals(raw)) {
                processSafely(raw, "Drain error");
            }
        }
    }

    private void processSafely(String raw, String errorLabel) {
        try {
            process(raw);
        } catch (Exception e) {
            System.err.println("[" + processId + "] " + errorLabel + ": " + e.getMessage());
        }
    }

    private void process(String raw) {
        Message msg    = MessageSerializer.deserialize(raw);
        long    before = clock.getCurrentTime();
        long    after  = clock.updateOnReceive(msg.getLamportTimestamp());

        boolean isTerminate = msg.getMessageType() == MessageType.TERMINATE;
        eventManager.publish(new LogEvent(
                processId,
                isTerminate ? EventType.TERMINATE_RECEIVE : EventType.RECEIVE,
                before, after,
                msg.getMessageId(), msg.getSenderId(),
                msg.getLamportTimestamp(), msg.getPayload()));

        if (isTerminate) {
            coordinator.markTerminateReceived(msg.getSenderId());
        }
    }
}
