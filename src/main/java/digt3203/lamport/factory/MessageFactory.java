package digt3203.lamport.factory;

import digt3203.lamport.communication.Message;
import digt3203.lamport.communication.MessageType;

/**
 * Factory for creating APPLICATION and TERMINATE messages.
 * Centralises message construction so no other class needs to know
 * the Message constructor signature or message-ID format.
 */
public class MessageFactory {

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
        String messageId = "M-" + senderId + "-" + String.format("%03d", seqNum);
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
        String messageId = "M-" + senderId + "-TERM-" + receiverId;
        return new Message(messageId, senderId, receiverId, MessageType.TERMINATE,
                           timestamp, "TERMINATE", 0, System.currentTimeMillis());
    }
}
