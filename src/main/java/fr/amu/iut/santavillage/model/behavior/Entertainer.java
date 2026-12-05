package fr.amu.iut.santavillage.model.behavior;

/**
 * Character that can have fun.
 * <p>
 * Implemented by: elves and visiting children.
 * Each time the activity is performed, the Christmas magic increases.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public interface Entertainer {

    /**
     * Makes the character have fun, unless it is resting or exhausted.
     *
     * @return {@code true} if the activity was performed
     */
    boolean haveFun();
}
