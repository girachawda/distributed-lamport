package digt3203.lamport.observer;

/**
 * Observer interface in the Observer pattern.
 * Implement this to receive notifications whenever a Lamport clock event occurs.
 */
public interface EventObserver {
    void onEvent(LogEvent event);
}
