package digt3203.lamport.strategy;

import java.util.List;

public interface DestinationSelectionStrategy {
    String selectDestination(List<String> peerIds);
}
