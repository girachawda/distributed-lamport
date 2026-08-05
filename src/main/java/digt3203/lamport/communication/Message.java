package digt3203.lamport.communication;

/**
 * Immutable value object representing one inter-process message.
 * All fields are set at construction time and never modified.
 */
public class Message {

    private final String      messageId;
    private final String      senderId;
    private final String      receiverId;
    private final MessageType messageType;
    private final long        lamportTimestamp;
    private final String      payload;
    private final int         sequenceNumber;
    private final long        physicalSendTime;  // wall-clock ms, logging/debug only

    public Message(String messageId, String senderId, String receiverId,
                   MessageType messageType, long lamportTimestamp,
                   String payload, int sequenceNumber, long physicalSendTime) {
        this.messageId        = messageId;
        this.senderId         = senderId;
        this.receiverId       = receiverId;
        this.messageType      = messageType;
        this.lamportTimestamp = lamportTimestamp;
        this.payload          = payload;
        this.sequenceNumber   = sequenceNumber;
        this.physicalSendTime = physicalSendTime;
    }

    public String      getMessageId()        { return messageId; }
    public String      getSenderId()         { return senderId; }
    public String      getReceiverId()       { return receiverId; }
    public MessageType getMessageType()      { return messageType; }
    public long        getLamportTimestamp() { return lamportTimestamp; }
    public String      getPayload()          { return payload; }
    public int         getSequenceNumber()   { return sequenceNumber; }
    public long        getPhysicalSendTime() { return physicalSendTime; }
}
