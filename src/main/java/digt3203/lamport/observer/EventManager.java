package digt3203.lamport.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Observable subject in the Observer pattern.
 * Holds a thread-safe list of EventObservers and notifies all of them
 * whenever a process event is published.
 * CopyOnWriteArrayList ensures that observer registration is safe even
 * if called from multiple threads.
 */
public class EventManager {

    private final List<EventObserver> observers = new CopyOnWriteArrayList<>();

    /** Registers an observer to be notified of future events. */
    public void subscribe(EventObserver observer) {
        observers.add(observer);
    }

    /** Publishes an event to all registered observers. Exceptions in one observer do not skip others. */
    public void publish(LogEvent event) {
        for (EventObserver observer : observers) {
            try {
                observer.onEvent(event);
            } catch (Exception e) {
                System.err.println("[EventManager] Observer error: " + e.getMessage());
            }
        }
    }
}
