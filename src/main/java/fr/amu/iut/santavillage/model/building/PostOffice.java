package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.behavior.Worker;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.PostalElf;
import fr.amu.iut.santavillage.model.character.VisitingChild;

/**
 * Post office: where postal elves work. Forbidden to creatures; visiting children may come and have fun.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class PostOffice extends Building {

    /**
     * Creates the building.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     */
    public PostOffice(String name, int surface, int capacity) {
        super(name, surface, capacity, false);
    }

    /**
     * Accepts postal elves and visiting children.
     *
     * @param character the character
     * @return {@code true} if allowed
     */
    @Override
    public boolean accepts(Character character) {
        return character instanceof PostalElf || character instanceof VisitingChild;
    }

    @Override
    protected void applyActivity(Character character) {
        if (character instanceof Worker worker) {
            worker.work();
        }
    }
}
