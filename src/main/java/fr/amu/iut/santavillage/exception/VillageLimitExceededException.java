package fr.amu.iut.santavillage.exception;

/**
 * Thrown when a new building would exceed the maximum surface or capacity of the village.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class VillageLimitExceededException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public VillageLimitExceededException(String message) {
        super(message);
    }
}
