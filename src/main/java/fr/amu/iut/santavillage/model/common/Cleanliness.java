package fr.amu.iut.santavillage.model.common;

/**
 * Cleanliness of a building: bad, correct or good.
 *
 * @author Ombeline Chaud, Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum Cleanliness {
    /** Bad: the building is dirty. */
    BAD,
    /** Correct. */
    CORRECT,
    /** Good: the building is clean. */
    GOOD;

    /**
     * Gives the next, dirtier level.
     *
     * @return GOOD becomes CORRECT, CORRECT and BAD become BAD
     */
    public Cleanliness degrade() {
        return this == GOOD ? CORRECT : BAD;
    }

    /**
     * Tells whether a building at this level needs maintenance.
     *
     * @return {@code true} unless the level is GOOD
     */
    public boolean isDirty() {
        return this != GOOD;
    }
}
