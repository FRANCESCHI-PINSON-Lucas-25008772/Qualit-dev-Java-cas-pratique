package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.behavior.Entertainer;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Humanoid;

/**
 * Toy shop: a place to have fun, forbidden to creatures.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class ToyShop extends Building {

    /**
     * Creates the building.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     */
    public ToyShop(String name, int surface, int capacity) {
        super(name, surface, capacity, false);
    }

    /**
     * Accepts humanoids only.
     *
     * @param character the character
     * @return {@code true} if allowed
     */
    @Override
    public boolean accepts(Character character) {
        return character instanceof Humanoid;
    }

    @Override
    protected void applyActivity(Character character) {
        if (character instanceof Entertainer entertainer) {
            entertainer.haveFun();
        }
    }
}
