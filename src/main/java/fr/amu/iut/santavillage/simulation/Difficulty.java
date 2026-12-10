package fr.amu.iut.santavillage.simulation;

/**
 * Difficulty of the game: how far the thresholds are from the initial magic, how fast the magic of
 * neglected characters fades, and how often the random events happen.
 *
 * @author Kalvin Duran
 * @version 1.0
 */
public enum Difficulty {
    /** For a first game. */
    EASY(1.55, 0.4, 1, 0.7),
    /** The balanced game. */
    NORMAL(1.65, 0.5, 1, 1.0),
    /** For experienced Santas. */
    HARD(1.72, 0.6, 2, 1.3);

    private final double winRatio;
    private final double loseRatio;
    private final int magicDecay;
    private final double eventFactor;

    Difficulty(double winRatio, double loseRatio, int magicDecay, double eventFactor) {
        this.winRatio = winRatio;
        this.loseRatio = loseRatio;
        this.magicDecay = magicDecay;
        this.eventFactor = eventFactor;
    }

    /**
     * Gives the winning threshold, as a ratio of the initial magic.
     *
     * @return the ratio, above 1
     */
    public double getWinRatio() {
        return winRatio;
    }

    /**
     * Gives the losing threshold, as a ratio of the initial magic.
     *
     * @return the ratio, under 1
     */
    public double getLoseRatio() {
        return loseRatio;
    }

    /**
     * Gives the magic lost each turn by a character for each of its troubles (starving, exhausted, dirty
     * building).
     *
     * @return the magic lost per trouble
     */
    public int getMagicDecay() {
        return magicDecay;
    }

    /**
     * Gives the factor applied to the probabilities of the random events.
     *
     * @return the factor
     */
    public double getEventFactor() {
        return eventFactor;
    }
}
