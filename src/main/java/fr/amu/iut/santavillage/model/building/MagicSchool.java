package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.character.Character;

/**
 * Magic school: where fantastic beings behave freely as such.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class MagicSchool extends Building {

    /**
     * Creates the building.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     */
    public MagicSchool(String name, int surface, int capacity) {
        super(name, surface, capacity, false);
    }

    /**
     * Accepts fantastic beings only.
     *
     * @param character the character
     * @return {@code true} if allowed
     */
    @Override
    public boolean accepts(Character character) {
        return character instanceof Fantastic;
    }

    @Override
    protected void applyActivity(Character character) {
        ((Fantastic) character).behaveFantastically();
    }
}
