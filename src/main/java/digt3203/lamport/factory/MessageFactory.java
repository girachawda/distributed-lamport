package digt3203.lamport.factory;

import digt3203.lamport.communication.Message;
import digt3203.lamport.communication.MessageType;

public class MessageFactory {

    private MessageFactory() {}

    public static Message createApplication(String senderId, String receiverId,
                                             long timestamp, int seqNum, String payload) {
        String messageId = "M-" + senderId + "-" + String.format("%03d", seqNum);
        return new Message(messageId, senderId, receiverId, MessageType.APPLICATION,
                           timestamp, payload, seqNum, System.currentTimeMillis());
    }

    public static Message createTerminate(String senderId, String receiverId, long timestamp) {
        String messageId = "M-" + senderId + "-TERM-" + receiverId;
        return new Message(messageId, senderId, receiverId, MessageType.TERMINATE,
                           timestamp, "TERMINATE", 0, System.currentTimeMillis());
    }
}
