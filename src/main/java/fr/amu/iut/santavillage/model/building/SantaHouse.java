package fr.amu.iut.santavillage.model.building;

/**
 * Santa's house: unique in the village and cannot host any character.
 * <p>
 * The uniqueness is checked by the village, which refuses a second Santa's house.
 *
 * @author Ombeline Chaud, Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class SantaHouse extends NonOccupiableBuilding {

    /** Surface of Santa's house. */
    public static final int SURFACE = 100;

    /** Creates Santa's house. */
    public SantaHouse() {
        super("Santa's house", SURFACE);
    }
}
