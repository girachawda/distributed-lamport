package digt3203.lamport.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventManager {

    // CopyOnWriteArrayList so subscribe() is safe to call from any thread
    private final List<EventObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(EventObserver observer) {
        observers.add(observer);
    }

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
