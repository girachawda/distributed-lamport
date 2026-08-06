package digt3203.lamport.factory;

import digt3203.lamport.communication.Message;
import digt3203.lamport.communication.MessageType;

/**
 * Factory for creating APPLICATION and TERMINATE messages.
 * Centralises message construction so no other class needs to know
 * the Message constructor signature or message-ID format.
 */
public class MessageFactory {

    private static final String ID_PREFIX = "M-";
    private static final String SEQ_FORMAT = "%03d";
    private static final int TERMINATE_SEQ_NUM = 0;

    private MessageFactory() {}

    /**
     * Creates an APPLICATION message.
     * @param senderId    the sending process ID
     * @param receiverId  the receiving process ID
     * @param timestamp   Lamport timestamp (already incremented before this call)
     * @param seqNum      per-sender sequence number, used to build the message ID
     * @param payload     application payload string (must not contain '|' or newline)
     */
    public static Message createApplication(String senderId, String receiverId,
                                             long timestamp, int seqNum, String payload) {
        String messageId = ID_PREFIX + senderId + "-" + String.format(SEQ_FORMAT, seqNum);
        return new Message(messageId, senderId, receiverId, MessageType.APPLICATION,
                           timestamp, payload, seqNum, System.currentTimeMillis());
    }

    /**
     * Creates a TERMINATE control message.
     * @param senderId   the process sending the terminate signal
     * @param receiverId the process being notified
     * @param timestamp  Lamport timestamp (already incremented before this call)
     */
    public static Message createTerminate(String senderId, String receiverId, long timestamp) {
        String messageId = ID_PREFIX + senderId + "-TERM-" + receiverId;
        return new Message(messageId, senderId, receiverId, MessageType.TERMINATE,
                           timestamp, "TERMINATE", TERMINATE_SEQ_NUM, System.currentTimeMillis());
    }
}
