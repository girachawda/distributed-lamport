package digt3203.lamport.factory;

import digt3203.lamport.communication.Message;
import digt3203.lamport.communication.MessageType;

public class MessageFactory {

    private static final String ID_PREFIX = "M-";
    private static final String SEQ_FORMAT = "%03d";
    private static final int TERMINATE_SEQ_NUM = 0;

    private MessageFactory() {}

    public static Message createApplication(String senderId, String receiverId,
                                             long timestamp, int seqNum, String payload) {
        String messageId = ID_PREFIX + senderId + "-" + String.format(SEQ_FORMAT, seqNum);
        return new Message(messageId, senderId, receiverId, MessageType.APPLICATION,
                           timestamp, payload, seqNum, System.currentTimeMillis());
    }

    public static Message createTerminate(String senderId, String receiverId, long timestamp) {
        String messageId = ID_PREFIX + senderId + "-TERM-" + receiverId;
        return new Message(messageId, senderId, receiverId, MessageType.TERMINATE,
                           timestamp, "TERMINATE", TERMINATE_SEQ_NUM, System.currentTimeMillis());
    }
}
