package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Reindeer: pulls Santa's sleigh.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Reindeer extends Creature {

    /**
     * Creates a reindeer.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public Reindeer(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public String move() {
        return getName() + " trots in the snow.";
    }

    @Override
    protected String sound() {
        return "Grunt grunt!";
    }
}
