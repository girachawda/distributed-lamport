package digt3203.lamport.strategy;

import java.util.List;
import java.util.Random;

public class RandomDestinationStrategy implements DestinationSelectionStrategy {

    private final Random random = new Random();

    @Override
    public String selectDestination(List<String> peerIds) {
        if (peerIds == null || peerIds.isEmpty()) {
            throw new IllegalArgumentException("Peer list must not be empty");
        }
        return peerIds.get(random.nextInt(peerIds.size()));
    }
}
