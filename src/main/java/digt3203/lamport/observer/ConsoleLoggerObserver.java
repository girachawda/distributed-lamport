package digt3203.lamport.observer;

/**
 * Observer that formats and prints log events to standard output.
 */
public class ConsoleLoggerObserver implements EventObserver {

    @Override
    public void onEvent(LogEvent event) {
        System.out.println(format(event));
    }

    static String format(LogEvent event) {
        switch (event.getEventType()) {
            case INTERNAL:
                return event.getProcessId() + " INTERNAL"
                     + " oldClock=" + event.getClockBefore()
                     + " newClock=" + event.getClockAfter()
                     + " payload=\"" + event.getPayload() + "\"";

            case SEND:
                return event.getProcessId() + " SEND"
                     + " messageId=" + event.getMessageId()
                     + " to " + event.getPeerId()
                     + " timestamp=" + event.getClockAfter()
                     + " payload=\"" + event.getPayload() + "\"";

            case RECEIVE:
                return event.getProcessId() + " RECEIVE"
                     + " messageId=" + event.getMessageId()
                     + " from " + event.getPeerId()
                     + " receivedTimestamp=" + event.getReceivedTimestamp()
                     + " oldClock=" + event.getClockBefore()
                     + " newClock=" + event.getClockAfter();

            case TERMINATE_SEND:
                return event.getProcessId() + " TERMINATE_SEND"
                     + " to " + event.getPeerId()
                     + " timestamp=" + event.getClockAfter();

            case TERMINATE_RECEIVE:
                return event.getProcessId() + " TERMINATE_RECEIVE"
                     + " from " + event.getPeerId()
                     + " receivedTimestamp=" + event.getReceivedTimestamp()
                     + " oldClock=" + event.getClockBefore()
                     + " newClock=" + event.getClockAfter();

            default:
                return event.getProcessId() + " UNKNOWN_EVENT";
        }
    }
}
