package fr.amu.iut.santavillage.factory;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.ChristmasFairy;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.LivingSnowman;
import fr.amu.iut.santavillage.model.character.NorthSpirit;
import fr.amu.iut.santavillage.model.character.PostalElf;
import fr.amu.iut.santavillage.model.character.Reindeer;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * The kinds of characters of the village, each one with its constructor and a plausible age range.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public enum CharacterType {
    /** Elf. */
    ELF("Elf", 30, 300, Elf::new),
    /** Postal elf. */
    POSTAL_ELF("Postal elf", 30, 300, PostalElf::new),
    /** Christmas fairy. */
    CHRISTMAS_FAIRY("Christmas fairy", 20, 500, ChristmasFairy::new),
    /** Visiting child. */
    VISITING_CHILD("Visiting child", 4, 12, VisitingChild::new),
    /** Reindeer. */
    REINDEER("Reindeer", 2, 15, Reindeer::new),
    /** Werewolf. */
    WEREWOLF("Werewolf", 18, 60, Werewolf::new),
    /** Living snowman. */
    LIVING_SNOWMAN("Living snowman", 0, 3, LivingSnowman::new),
    /** North spirit. */
    NORTH_SPIRIT("North spirit", 100, 1000, NorthSpirit::new);

    /**
     * Creates a character from its name, gender and age: a constructor reference.
     */
    @FunctionalInterface
    interface Constructor {

        /**
         * Creates the character.
         *
         * @param name   the name
         * @param gender the gender
         * @param age    the age
         * @return the new character
         */
        Character create(String name, Gender gender, int age);
    }

    private final String label;
    private final int minAge;
    private final int maxAge;
    private final Constructor constructor;

    CharacterType(String label, int minAge, int maxAge, Constructor constructor) {
        this.label = label;
        this.minAge = minAge;
        this.maxAge = maxAge;
        this.constructor = constructor;
    }

    /**
     * Gives the name of the kind, for display.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Gives the youngest plausible age.
     *
     * @return the minimum age, in years
     */
    public int getMinAge() {
        return minAge;
    }

    /**
     * Gives the oldest plausible age.
     *
     * @return the maximum age, in years
     */
    public int getMaxAge() {
        return maxAge;
    }

    Character newCharacter(String name, Gender gender, int age) {
        return constructor.create(name, gender, age);
    }
}
