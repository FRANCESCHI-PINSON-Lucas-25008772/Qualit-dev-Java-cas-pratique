package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Non-human character: reindeer, werewolf, living snowman or North spirit.
 * <p>
 * Creatures may devour humanoids during deadly encounters and are kept in enclosures.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public abstract sealed class Creature extends Character
        permits Reindeer, Werewolf, LivingSnowman, NorthSpirit {

    /**
     * Creates a creature.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    protected Creature(String name, Gender gender, int age) {
        super(name, gender, age);
    }
}
