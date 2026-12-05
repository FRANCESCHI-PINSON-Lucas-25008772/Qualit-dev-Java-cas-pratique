package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.behavior.Entertainer;
import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.character.Character;

/**
 * Playground: an open-air place to have fun and to behave freely as a fantastic being.
 * It needs frequent maintenance: it gets dirty twice as fast.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Playground extends Building {

    /**
     * Creates the building.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     */
    public Playground(String name, int surface, int capacity) {
        super(name, surface, capacity, true);
    }

    /**
     * Accepts the characters that can have fun or behave fantastically.
     *
     * @param character the character
     * @return {@code true} if allowed
     */
    @Override
    public boolean accepts(Character character) {
        return character instanceof Entertainer || character instanceof Fantastic;
    }

    /** Gets dirty twice as fast as other buildings. */
    @Override
    public void getDirty() {
        super.getDirty();
        super.getDirty();
    }

    @Override
    protected void applyActivity(Character character) {
        if (character instanceof Entertainer entertainer) {
            entertainer.haveFun();
        } else if (character instanceof Fantastic fantastic) {
            fantastic.behaveFantastically();
        }
    }
}
