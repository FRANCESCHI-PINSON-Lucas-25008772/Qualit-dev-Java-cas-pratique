package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;

/**
 * Building that cannot host any character (Santa's house, the clock tower, storehouses).
 *
 * @author Ombeline Chaud, Mathis Lauriol-Torcq
 * @version 1.0
 */
public abstract class NonOccupiableBuilding extends Building {

    /**
     * Creates a closed building with no capacity.
     *
     * @param name    the name, neither {@code null} nor blank
     * @param surface the surface in square metres, strictly positive
     */
    protected NonOccupiableBuilding(String name, int surface) {
        super(name, surface, 0, false);
    }

    /**
     * Refuses every character.
     *
     * @param character any character
     * @return always {@code false}
     */
    @Override
    public boolean accepts(Character character) {
        return false;
    }

    /**
     * Does nothing: nobody is ever inside.
     *
     * @param character never called
     */
    @Override
    protected void applyActivity(Character character) {
        // Nobody can be inside, so there is no activity.
    }
}
