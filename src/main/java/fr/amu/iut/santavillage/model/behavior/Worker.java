package fr.amu.iut.santavillage.model.behavior;

/**
 * Character that can work.
 * <p>
 * Implemented by: elves, postal elves and Christmas fairies.
 * Each time the activity is performed, the Christmas magic increases.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public interface Worker {

    /**
     * Makes the character work, unless it is resting or exhausted.
     *
     * @return {@code true} if the activity was performed
     */
    boolean work();
}
