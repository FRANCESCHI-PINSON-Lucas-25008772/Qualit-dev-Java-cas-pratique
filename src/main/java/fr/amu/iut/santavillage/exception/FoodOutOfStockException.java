package fr.amu.iut.santavillage.exception;

/**
 * Thrown when some food is taken from a storehouse that has none left.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class FoodOutOfStockException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message the explanation, shown to the user
     */
    public FoodOutOfStockException(String message) {
        super(message);
    }
}
