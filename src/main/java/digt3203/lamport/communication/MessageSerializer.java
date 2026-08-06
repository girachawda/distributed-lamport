package digt3203.lamport.communication;

// Wire format: messageId|senderId|receiverId|messageType|lamportTimestamp|sequenceNumber|physicalSendTime|payload
// Payload must not contain '|' or newline characters.
public class MessageSerializer {

    private static final char DELIMITER = '|';

    public static String serialize(Message msg) {
        return msg.getMessageId()          + DELIMITER
             + msg.getSenderId()           + DELIMITER
             + msg.getReceiverId()         + DELIMITER
             + msg.getMessageType().name() + DELIMITER
             + msg.getLamportTimestamp()   + DELIMITER
             + msg.getSequenceNumber()     + DELIMITER
             + msg.getPhysicalSendTime()   + DELIMITER
             + msg.getPayload();
    }

    public static Message deserialize(String line) {
        String[] parts = line.split("\\|", 8);
        if (parts.length < 8) {
            throw new IllegalArgumentException("Malformed message: " + line);
        }
        String      messageId        = parts[0];
        String      senderId         = parts[1];
        String      receiverId       = parts[2];
        MessageType messageType      = MessageType.valueOf(parts[3]);
        long        lamportTimestamp = Long.parseLong(parts[4]);
        int         sequenceNumber   = Integer.parseInt(parts[5]);
        long        physicalSendTime = Long.parseLong(parts[6]);
        String      payload          = parts[7];

        return new Message(messageId, senderId, receiverId, messageType,
                           lamportTimestamp, payload, sequenceNumber, physicalSendTime);
    }
}
