package digt3203.lamport.factory;

import digt3203.lamport.clock.LamportClock;
import digt3203.lamport.configuration.ConfigurationManager;
import digt3203.lamport.observer.ConsoleLoggerObserver;
import digt3203.lamport.observer.EventManager;
import digt3203.lamport.observer.FileLoggerObserver;
import digt3203.lamport.process.DistributedProcess;
import digt3203.lamport.process.TerminationCoordinator;
import digt3203.lamport.strategy.DestinationSelectionStrategy;
import digt3203.lamport.strategy.EventScheduleStrategy;

/**
 * Factory for constructing a fully-wired DistributedProcess.
 * Centralises component assembly so ProcessMain stays thin.
 */
public class ProcessFactory {

    private ProcessFactory() {}

    /**
     * Builds and wires all components for the given process ID.
     *
     * @param processId     the process being constructed (e.g. "P1")
     * @param config        loaded ConfigurationManager singleton
     * @param destStrategy  destination selection strategy
     * @param schedStrategy event schedule strategy
     * @return a fully assembled DistributedProcess, ready to start
     */
    public static DistributedProcess build(String processId,
                                            ConfigurationManager config,
                                            DestinationSelectionStrategy destStrategy,
                                            EventScheduleStrategy schedStrategy) {
        LamportClock clock = new LamportClock();

        EventManager eventManager = new EventManager();
        eventManager.subscribe(new ConsoleLoggerObserver());
        eventManager.subscribe(new FileLoggerObserver(processId));

        TerminationCoordinator coordinator =
                new TerminationCoordinator(config.getPeerIds(processId));

        return new DistributedProcess(processId, clock, eventManager,
                                       coordinator, config, destStrategy, schedStrategy);
    }
}
