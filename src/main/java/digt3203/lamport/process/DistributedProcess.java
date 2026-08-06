package digt3203.lamport.process;

import digt3203.lamport.clock.LamportClock;
import digt3203.lamport.configuration.ConfigurationManager;
import digt3203.lamport.observer.EventManager;
import digt3203.lamport.strategy.DestinationSelectionStrategy;
import digt3203.lamport.strategy.EventScheduleStrategy;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Orchestrator for one distributed process. Owns all internal threads and coordinates
 * startup and graceful shutdown.
 *
 * Scheduling parameters (documented for the report):
 *   Event delay range : 300ms – 1200ms
 *   Send probability  : 60%   (via EventScheduleStrategy)
 *   Internal prob.    : 40%   (InternalEventGenerator runs independently)
 *   Message limit     : 100 APPLICATION messages per process
 */
public class DistributedProcess {

    public static final int MIN_DELAY_MS = 300;
    public static final int MAX_DELAY_MS = 1200;

    private final String                  processId;
    private final LamportClock            clock;
    private final EventManager            eventManager;
    private final TerminationCoordinator  coordinator;
    private final BlockingQueue<String>   incomingQueue;
    private final Receiver                receiver;
    private final MessageProcessor        messageProcessor;
    private final Sender                  sender;
    private final InternalEventGenerator  internalEventGenerator;

    public DistributedProcess(String processId,
                               LamportClock clock,
                               EventManager eventManager,
                               TerminationCoordinator coordinator,
                               ConfigurationManager config,
                               DestinationSelectionStrategy destStrategy,
                               EventScheduleStrategy schedStrategy) {
        this.processId    = processId;
        this.clock        = clock;
        this.eventManager = eventManager;
        this.coordinator  = coordinator;
        this.incomingQueue = new LinkedBlockingQueue<>();

        List<String> peerIds = config.getPeerIds(processId);
        int port = config.getConfig(processId).getPort();

        this.receiver              = new Receiver(processId, port, incomingQueue);
        this.messageProcessor      = new MessageProcessor(processId, clock, eventManager, coordinator, incomingQueue);
        this.sender                = new Sender(processId, clock, eventManager, coordinator,
                                                destStrategy, schedStrategy, peerIds,
                                                MIN_DELAY_MS, MAX_DELAY_MS, config);
        this.internalEventGenerator = new InternalEventGenerator(
                processId, clock, eventManager, MIN_DELAY_MS, MAX_DELAY_MS);
    }

    /** Starts all internal threads. */
    public void start() {
        System.out.println("[" + processId + "] Starting...");
        receiver.start();
        messageProcessor.start();
        internalEventGenerator.start();
        sender.start();
        System.out.println("[" + processId + "] All threads started.");
    }

    /**
     * Blocks until clean shutdown:
     * 1. Sender finishes 100 APPLICATION sends and fires TERMINATEs.
     * 2. All 3 peer TERMINATEs have been received.
     * 3. incomingQueue has been drained.
     * Then prints the final Lamport clock value and releases I/O threads.
     */
    public void awaitShutdown() throws InterruptedException {
        sender.join();
        coordinator.awaitAllTerminates();

        incomingQueue.put(MessageProcessor.POISON_PILL);
        messageProcessor.join();

        receiver.shutdown();
        internalEventGenerator.interrupt();

        long finalClock = clock.getCurrentTime();
        System.out.println("[" + processId + "] FINAL Lamport clock value: " + finalClock);
        System.out.println("[" + processId + "] Sent " + coordinator.getAppSentCount() + " application messages.");
        System.out.println("[" + processId + "] Received TERMINATE from "
                + coordinator.getTerminatesReceivedCount() + " peers.");
        System.out.println("[" + processId + "] Shutdown complete.");
    }

    public String      getProcessId() { return processId; }
    public LamportClock getClock()    { return clock; }
}
