package digt3203.lamport.strategy;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Selects destination processes in round-robin order.
 * Optional testing strategy — not the required policy for Project A submission.
 * Useful for producing deterministic, easily-verifiable execution traces during testing.
 */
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
