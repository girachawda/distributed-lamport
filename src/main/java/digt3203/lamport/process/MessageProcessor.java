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

/**
 * Consumer in the Producer-Consumer pattern.
 *
 * Drains the incomingQueue filled by Receiver, deserializes each message,
 * updates the Lamport clock, and publishes the appropriate log event.
 * For TERMINATE messages, notifies the TerminationCoordinator.
 *
 * Exits cleanly on poison pill, then drains any remaining queued messages
 * before terminating to satisfy the spec's "process queued messages before exit" rule.
 */
public class MessageProcessor extends Thread {

    /** Sentinel value placed in the queue to signal this thread to stop. */
    static final String POISON_PILL = "__SHUTDOWN__";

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
                String raw = incomingQueue.poll(200, TimeUnit.MILLISECONDS);
                if (raw == null) continue;
                if (POISON_PILL.equals(raw)) break;
                process(raw);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("[" + processId + "] MessageProcessor error: " + e.getMessage());
            }
        }

        // Drain remaining messages after poison pill
        String raw;
        while ((raw = incomingQueue.poll()) != null) {
            if (!POISON_PILL.equals(raw)) {
                try { process(raw); } catch (Exception e) {
                    System.err.println("[" + processId + "] Drain error: " + e.getMessage());
                }
            }
        }
    }

    private void process(String raw) {
        Message msg    = MessageSerializer.deserialize(raw);
        long    before = clock.getCurrentTime();
        long    after  = clock.updateOnReceive(msg.getLamportTimestamp());

        if (msg.getMessageType() == MessageType.TERMINATE) {
            eventManager.publish(new LogEvent(
                    processId, EventType.TERMINATE_RECEIVE,
                    before, after,
                    msg.getMessageId(), msg.getSenderId(),
                    msg.getLamportTimestamp(), msg.getPayload()));
            coordinator.markTerminateReceived(msg.getSenderId());
        } else {
            eventManager.publish(new LogEvent(
                    processId, EventType.RECEIVE,
                    before, after,
                    msg.getMessageId(), msg.getSenderId(),
                    msg.getLamportTimestamp(), msg.getPayload()));
        }
    }
}
