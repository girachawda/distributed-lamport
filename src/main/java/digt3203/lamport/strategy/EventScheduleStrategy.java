package digt3203.lamport.strategy;

/**
 * Strategy interface for deciding, at each scheduling step, whether the next
 * local action is a send event or an internal event.
 */
public interface EventScheduleStrategy {
    /**
     * @return true if the next event should be a SEND; false for an INTERNAL event
     */
    boolean isSendEvent();
}
