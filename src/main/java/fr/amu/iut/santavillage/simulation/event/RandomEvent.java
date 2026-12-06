package fr.amu.iut.santavillage.simulation.event;

import java.util.random.RandomGenerator;

/**
 * An event that only touches some characters or buildings, each one with a given probability.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public abstract class RandomEvent implements VillageEvent {

    private final double probability;

    /**
     * Creates an event with its probability.
     *
     * @param probability the chance, between 0 and 1, that one target is touched
     * @throws IllegalArgumentException if the probability is not between 0 and 1
     */
    protected RandomEvent(double probability) {
        if (probability < 0 || probability > 1) {
            throw new IllegalArgumentException("A probability is between 0 and 1.");
        }
        this.probability = probability;
    }

    /**
     * Draws whether one target is touched.
     *
     * @param random the source of randomness
     * @return {@code true} with the probability of this event
     */
    protected boolean draw(RandomGenerator random) {
        return random.nextDouble() < probability;
    }

    /**
     * Gives the probability that one target is touched.
     *
     * @return the probability, between 0 and 1
     */
    public double getProbability() {
        return probability;
    }
}
