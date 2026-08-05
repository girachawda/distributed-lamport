package digt3203.lamport.observer;

/** Enumeration of all loggable event types in the distributed process. */
public enum EventType {
    INTERNAL,
    SEND,
    RECEIVE,
    TERMINATE_SEND,
    TERMINATE_RECEIVE
}
