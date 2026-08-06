package digt3203.lamport.communication;

import java.util.regex.Pattern;

/**
 * Converts Message objects to and from the wire format.
 * Wire format (pipe-delimited, single line):
 *   messageId|senderId|receiverId|messageType|lamportTimestamp|sequenceNumber|physicalSendTime|payload
 * The payload field must not contain '|' or newline characters.
 */
public class MessageSerializer {

    private static final char DELIMITER = '|';
    private static final int FIELD_COUNT = 8;
    private static final String SPLIT_PATTERN = Pattern.quote(String.valueOf(DELIMITER));

    /** Serializes a Message to a single line (no trailing newline). */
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

    /** Deserializes a single wire-format line back into a Message. */
    public static Message deserialize(String line) {
        String[] parts = line.split(SPLIT_PATTERN, FIELD_COUNT);
        if (parts.length < FIELD_COUNT) {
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
