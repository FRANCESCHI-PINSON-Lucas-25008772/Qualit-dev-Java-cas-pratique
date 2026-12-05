package fr.amu.iut.santavillage.exception;

/**
 * Thrown when Santa has no action left for the current turn.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class ActionLimitReachedException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public ActionLimitReachedException(String message) {
        super(message);
    }
}
