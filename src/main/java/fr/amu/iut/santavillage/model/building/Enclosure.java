package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Creature;

/**
 * Enclosure: creatures come here to rest, but only one kind of creature at a time.
 * Some enclosures are in the open air.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Enclosure extends Building {

    /**
     * Creates an enclosure.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     * @param outdoor  {@code true} for an open enclosure
     */
    public Enclosure(String name, int surface, int capacity, boolean outdoor) {
        super(name, surface, capacity, outdoor);
    }

    /**
     * Accepts a creature if the enclosure is empty or already hosts the same kind of creature.
     *
     * @param character the character
     * @return {@code true} for a creature of the kind already inside (or any creature if empty)
     */
    @Override
    public boolean accepts(Character character) {
        if (!(character instanceof Creature)) {
            return false;
        }
        return isEmpty() || getCharacters().get(0).getClass() == character.getClass();
    }

    @Override
    protected void applyActivity(Character character) {
        restHere(character);
    }

    @Override
    protected boolean isRestingPlace() {
        return true;
    }
}
