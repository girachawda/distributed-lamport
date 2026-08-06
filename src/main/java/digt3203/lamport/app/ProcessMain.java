package digt3203.lamport.app;

import digt3203.lamport.configuration.ConfigurationManager;
import digt3203.lamport.factory.ProcessFactory;
import digt3203.lamport.process.DistributedProcess;
import digt3203.lamport.strategy.RandomDestinationStrategy;
import digt3203.lamport.strategy.RandomEventScheduleStrategy;

public class ProcessMain {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Usage: java -jar lamport.jar <processId> [configFile]");
            System.exit(1);
        }

        String processId  = args[0];
        String configFile = args.length > 1 ? args[1] : "config.txt";

        try {
            ConfigurationManager config = ConfigurationManager.getInstance();
            config.load(configFile);

            if (config.getConfig(processId) == null) {
                System.err.println("Process ID '" + processId + "' not found in " + configFile);
                System.exit(1);
            }

            System.out.println("=== DIGT 3203 Lamport Logical Clocks ===");
            System.out.println("Process:    " + processId);
            System.out.println("Config:     " + configFile);
            System.out.println("Send prob:  60%  |  Internal prob: 40%");
            System.out.println("Delay:      300ms - 1200ms");
            System.out.println("Max sends:  100 application messages");
            System.out.println("=========================================");

            DistributedProcess process = ProcessFactory.build(
                    processId,
                    config,
                    new RandomDestinationStrategy(),
                    new RandomEventScheduleStrategy(0.60)
            );

            process.start();
            process.awaitShutdown();

        } catch (Exception e) {
            System.err.println("[" + processId + "] Fatal error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
