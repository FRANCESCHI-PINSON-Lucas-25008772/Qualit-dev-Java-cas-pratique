package fr.amu.iut.santavillage.exception;

/**
 * Thrown when a second Santa's house or clock tower is added to the village.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class UniqueBuildingException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public UniqueBuildingException(String message) {
        super(message);
    }
}
