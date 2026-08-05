package digt3203.lamport.strategy;

import java.util.List;

/**
 * Strategy interface for selecting the destination process when sending a message.
 * Implementations must never return the sender's own ID and must only return IDs
 * from the provided peers list.
 */
public interface DestinationSelectionStrategy {
    /**
     * @param peerIds list of valid destination process IDs (excludes self)
     * @return the selected destination process ID
     */
    String selectDestination(List<String> peerIds);
}
