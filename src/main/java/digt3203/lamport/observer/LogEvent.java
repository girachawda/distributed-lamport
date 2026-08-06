package digt3203.lamport.observer;

/**
 * Immutable value object carrying all data needed to log one event.
 * Published by the process threads; consumed by registered EventObservers.
 */
public class LogEvent {

    public static final long NO_RECEIVED_TIMESTAMP = 0;

    private final String    processId;
    private final EventType eventType;
    private final long      clockBefore;
    private final long      clockAfter;
    private final String    messageId;         // null for INTERNAL events
    private final String    peerId;            // senderId for RECEIVE; receiverId for SEND
    private final long      receivedTimestamp; // only meaningful for RECEIVE events
    private final String    payload;

    public LogEvent(String processId, EventType eventType,
                    long clockBefore, long clockAfter,
                    String messageId, String peerId,
                    long receivedTimestamp, String payload) {
        this.processId         = processId;
        this.eventType         = eventType;
        this.clockBefore       = clockBefore;
        this.clockAfter        = clockAfter;
        this.messageId         = messageId;
        this.peerId            = peerId;
        this.receivedTimestamp = receivedTimestamp;
        this.payload           = payload;
    }

    public String    getProcessId()         { return processId; }
    public EventType getEventType()         { return eventType; }
    public long      getClockBefore()       { return clockBefore; }
    public long      getClockAfter()        { return clockAfter; }
    public String    getMessageId()         { return messageId; }
    public String    getPeerId()            { return peerId; }
    public long      getReceivedTimestamp() { return receivedTimestamp; }
    public String    getPayload()           { return payload; }
}
