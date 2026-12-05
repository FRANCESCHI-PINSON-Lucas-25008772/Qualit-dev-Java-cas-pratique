package fr.amu.iut.santavillage.exception;

/**
 * Thrown when a building is maintained while it is clean or not empty.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class MaintenanceNotAllowedException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public MaintenanceNotAllowedException(String message) {
        super(message);
    }
}
