package fr.amu.iut.santavillage.exception;

/**
 * Thrown when a kind of character is not allowed in a building.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class CharacterNotAllowedException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public CharacterNotAllowedException(String message) {
        super(message);
    }
}
