package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.behavior.Worker;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.ChristmasFairy;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.VisitingChild;

/**
 * Workshop: where elves and Christmas fairies work. Forbidden to creatures; visiting children may come and have fun.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Workshop extends Building {

    /**
     * Creates the building.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     */
    public Workshop(String name, int surface, int capacity) {
        super(name, surface, capacity, false);
    }

    /**
     * Accepts elves, Christmas fairies and visiting children.
     *
     * @param character the character
     * @return {@code true} if allowed
     */
    @Override
    public boolean accepts(Character character) {
        return character instanceof Elf || character instanceof ChristmasFairy || character instanceof VisitingChild;
    }

    @Override
    protected void applyActivity(Character character) {
        if (character instanceof Worker worker) {
            worker.work();
        }
    }
}
