package digt3203.lamport.strategy;

import java.util.Random;

/**
 * Randomly decides send vs internal events according to a configurable probability.
 * Default: 60% send, 40% internal — matches the rubric example and is documented
 * in the project report.
 */
public class RandomEventScheduleStrategy implements EventScheduleStrategy {

    private final double sendProbability;
    private final Random random = new Random();

    /**
     * @param sendProbability probability in [0.0, 1.0] that the next event is a send
     */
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
