package digt3203.lamport.observer;

/**
 * Observer that formats and prints log events to standard output.
 */
public class ConsoleLoggerObserver implements EventObserver {

    @Override
    public void onEvent(LogEvent event) {
        System.out.println(format(event));
    }

    static String format(LogEvent e) {
        switch (e.getEventType()) {
            case INTERNAL:
                return e.getProcessId() + " INTERNAL"
                     + " oldClock=" + e.getClockBefore()
                     + " newClock=" + e.getClockAfter()
                     + " payload=\"" + e.getPayload() + "\"";

            case SEND:
                return e.getProcessId() + " SEND"
                     + " messageId=" + e.getMessageId()
                     + " to " + e.getPeerId()
                     + " timestamp=" + e.getClockAfter()
                     + " payload=\"" + e.getPayload() + "\"";

            case RECEIVE:
                return e.getProcessId() + " RECEIVE"
                     + " messageId=" + e.getMessageId()
                     + " from " + e.getPeerId()
                     + " receivedTimestamp=" + e.getReceivedTimestamp()
                     + " oldClock=" + e.getClockBefore()
                     + " newClock=" + e.getClockAfter();

            case TERMINATE_SEND:
                return e.getProcessId() + " TERMINATE_SEND"
                     + " to " + e.getPeerId()
                     + " timestamp=" + e.getClockAfter();

            case TERMINATE_RECEIVE:
                return e.getProcessId() + " TERMINATE_RECEIVE"
                     + " from " + e.getPeerId()
                     + " receivedTimestamp=" + e.getReceivedTimestamp()
                     + " oldClock=" + e.getClockBefore()
                     + " newClock=" + e.getClockAfter();

            default:
                return e.getProcessId() + " UNKNOWN_EVENT";
        }
    }
}
