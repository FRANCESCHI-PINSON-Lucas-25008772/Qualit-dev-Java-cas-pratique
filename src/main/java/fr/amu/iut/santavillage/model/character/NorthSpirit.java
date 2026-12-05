package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * North spirit: a fantastic being made of wind and aurora.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class NorthSpirit extends Creature implements Fantastic {

    /**
     * Creates a North spirit.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public NorthSpirit(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean behaveFantastically() {
        return doActivity();
    }

    @Override
    public String move() {
        return getName() + " drifts like an aurora.";
    }

    @Override
    protected String sound() {
        return "Whooosh...";
    }
}
