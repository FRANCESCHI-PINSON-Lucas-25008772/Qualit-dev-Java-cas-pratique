package fr.amu.iut.santavillage.exception;

/**
 * Thrown when a character enters a building that has no room left.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class BuildingFullException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public BuildingFullException(String message) {
        super(message);
    }
}
