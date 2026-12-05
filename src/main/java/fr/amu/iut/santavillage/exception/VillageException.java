package fr.amu.iut.santavillage.exception;

/**
 * Parent of every business error of the village: an action that is not allowed by the rules
 * (building full, character not allowed, food out of stock...).
 * <p>
 * It is a checked exception: the caller must handle it, typically by showing the message to the user.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public abstract class VillageException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    protected VillageException(String message) {
        super(message);
    }
}
