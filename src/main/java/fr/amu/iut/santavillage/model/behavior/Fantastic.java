package fr.amu.iut.santavillage.model.behavior;

/**
 * Character that can behave as a fantastic being.
 * <p>
 * Implemented by: elves, Christmas fairies, werewolves, living snowmen and North spirits.
 * Each time the activity is performed, the Christmas magic increases.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public interface Fantastic {

    /**
     * Makes the character behave as a fantastic being, unless it is resting or exhausted.
     *
     * @return {@code true} if the activity was performed
     */
    boolean behaveFantastically();
}
