package digt3203.lamport.process;

import digt3203.lamport.clock.LamportClock;
import digt3203.lamport.communication.Message;
import digt3203.lamport.communication.MessageSerializer;
import digt3203.lamport.configuration.ConfigurationManager;
import digt3203.lamport.configuration.ProcessConfig;
import digt3203.lamport.factory.MessageFactory;
import digt3203.lamport.observer.EventManager;
import digt3203.lamport.observer.EventType;
import digt3203.lamport.observer.LogEvent;
import digt3203.lamport.strategy.DestinationSelectionStrategy;
import digt3203.lamport.strategy.EventScheduleStrategy;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Random;

/**
 * Scheduling loop thread for one distributed process.
 *
 * At each step: sleeps a random delay, then uses EventScheduleStrategy to decide
 * whether this step is a SEND event or skipped (internal events run independently
 * on InternalEventGenerator). After 100 APPLICATION messages, sends TERMINATE to
 * all peers and exits.
 *
 * Uses short-lived TCP connections (one socket per message). Retries on connection
 * failure to handle the startup race where a destination's ServerSocket may not yet
 * be listening.
 */
public class Sender extends Thread {

    private static final int MAX_CONNECT_RETRIES = 5;
    private static final int RETRY_DELAY_MS      = 500;

    private final String                       processId;
    private final LamportClock                 clock;
    private final EventManager                 eventManager;
    private final TerminationCoordinator       coordinator;
    private final DestinationSelectionStrategy destStrategy;
    private final EventScheduleStrategy        schedStrategy;
    private final List<String>                 peerIds;
    private final int                          minDelayMs;
    private final int                          maxDelayMs;
    private final ConfigurationManager         config;
    private final Random                       random = new Random();

    public Sender(String processId, LamportClock clock, EventManager eventManager,
                  TerminationCoordinator coordinator,
                  DestinationSelectionStrategy destStrategy,
                  EventScheduleStrategy schedStrategy,
                  List<String> peerIds,
                  int minDelayMs, int maxDelayMs,
                  ConfigurationManager config) {
        super("Sender-" + processId);
        setDaemon(false);
        this.processId     = processId;
        this.clock         = clock;
        this.eventManager  = eventManager;
        this.coordinator   = coordinator;
        this.destStrategy  = destStrategy;
        this.schedStrategy = schedStrategy;
        this.peerIds       = peerIds;
        this.minDelayMs    = minDelayMs;
        this.maxDelayMs    = maxDelayMs;
        this.config        = config;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(nextDelay());

                if (!schedStrategy.isSendEvent()) {
                    // InternalEventGenerator handles internal events on its own thread
                    continue;
                }

                int seq = coordinator.incrementAppSent();
                if (seq > TerminationCoordinator.MAX_APP_MESSAGES) {
                    break; // another iteration raced past 100
                }

                sendApplicationMessage(seq);

                if (seq == TerminationCoordinator.MAX_APP_MESSAGES) {
                    coordinator.markSendingDone();
                    sendTerminateMessages();
                    break;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void sendApplicationMessage(int seq) {
        String  dest      = destStrategy.selectDestination(peerIds);
        long    before    = clock.getCurrentTime();
        long    timestamp = clock.incrementForSend();
        String  payload   = "msg_" + seq + "_from_" + processId;
        Message msg       = MessageFactory.createApplication(processId, dest, timestamp, seq, payload);
        dispatch(msg, dest, EventType.SEND, payload, before, timestamp);
    }

    private void sendTerminateMessages() {
        for (String peer : peerIds) {
            long    before    = clock.getCurrentTime();
            long    timestamp = clock.incrementForSend();
            Message term      = MessageFactory.createTerminate(processId, peer, timestamp);
            dispatch(term, peer, EventType.TERMINATE_SEND, "TERMINATE", before, timestamp);
        }
    }

    private void dispatch(Message msg, String dest, EventType type, String payload,
                          long before, long timestamp) {
        if (sendMessage(msg, dest)) {
            eventManager.publish(new LogEvent(
                    processId, type,
                    before, timestamp,
                    msg.getMessageId(), dest,
                    LogEvent.NO_RECEIVED_TIMESTAMP, payload));
        } else if (type == EventType.TERMINATE_SEND) {
            System.err.println("[" + processId + "] Failed to send TERMINATE to " + dest);
        } else {
            System.err.println("[" + processId + "] Failed to deliver " + msg.getMessageId() + " to " + dest);
        }
    }

    private boolean sendMessage(Message msg, String destId) {
        ProcessConfig destConfig = config.getConfig(destId);
        if (destConfig == null) {
            System.err.println("[" + processId + "] No config for: " + destId);
            return false;
        }
        for (int attempt = 1; attempt <= MAX_CONNECT_RETRIES; attempt++) {
            try (Socket socket = new Socket(destConfig.getHost(), destConfig.getPort());
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
                writer.println(MessageSerializer.serialize(msg));
                return true;
            } catch (IOException e) {
                if (attempt < MAX_CONNECT_RETRIES && !sleepBeforeRetry()) {
                    return false;
                }
            }
        }
        return false;
    }

    private int nextDelay() {
        return minDelayMs + random.nextInt(maxDelayMs - minDelayMs + 1);
    }

    private boolean sleepBeforeRetry() {
        try {
            Thread.sleep(RETRY_DELAY_MS);
            return true;
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
