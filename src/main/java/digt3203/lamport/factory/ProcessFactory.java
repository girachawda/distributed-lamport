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

public class ProcessFactory {

    private ProcessFactory() {}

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
