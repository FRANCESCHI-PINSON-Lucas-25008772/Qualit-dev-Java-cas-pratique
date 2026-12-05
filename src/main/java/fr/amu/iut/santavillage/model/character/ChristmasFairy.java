package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.behavior.Worker;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Christmas fairy: works in the workshops and is a fantastic being.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class ChristmasFairy extends Humanoid implements Worker, Fantastic {

    /**
     * Creates a Christmas fairy.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public ChristmasFairy(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean work() {
        return doWork();
    }

    @Override
    public boolean behaveFantastically() {
        return doActivity();
    }

    @Override
    public String move() {
        return getName() + " flutters through the air.";
    }

    @Override
    protected String sound() {
        return "Tinkle tinkle!";
    }
}
