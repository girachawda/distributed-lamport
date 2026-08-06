package digt3203.lamport.strategy;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

// Not used in the submission — available for deterministic testing
public class RoundRobinDestinationStrategy implements DestinationSelectionStrategy {

    private final AtomicInteger counter = new AtomicInteger(0);

    @Override
    public String selectDestination(List<String> peerIds) {
        if (peerIds == null || peerIds.isEmpty()) {
            throw new IllegalArgumentException("Peer list must not be empty");
        }
        int index = counter.getAndIncrement() % peerIds.size();
        return peerIds.get(index);
    }
}
