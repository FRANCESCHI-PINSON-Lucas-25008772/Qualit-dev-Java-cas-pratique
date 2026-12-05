package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Werewolf: a fantastic creature living in packs.
 * <p>
 * The pack-related characteristics (rank, strength, domination...) are added with the colony.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Werewolf extends Creature implements Fantastic {

    /**
     * Creates a werewolf.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public Werewolf(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean behaveFantastically() {
        return doActivity();
    }

    @Override
    public String move() {
        return getName() + " prowls on all fours.";
    }

    @Override
    protected String sound() {
        return "Aoooooh!";
    }
}
