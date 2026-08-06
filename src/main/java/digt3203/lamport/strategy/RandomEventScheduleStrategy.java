package digt3203.lamport.strategy;

import java.util.Random;

public class RandomEventScheduleStrategy implements EventScheduleStrategy {

    private final double sendProbability;
    private final Random random = new Random();

    public RandomEventScheduleStrategy(double sendProbability) {
        if (sendProbability < 0.0 || sendProbability > 1.0) {
            throw new IllegalArgumentException("sendProbability must be in [0, 1]");
        }
        this.sendProbability = sendProbability;
    }

    @Override
    public boolean isSendEvent() {
        return random.nextDouble() < sendProbability;
    }

    public double getSendProbability() { return sendProbability; }
}
