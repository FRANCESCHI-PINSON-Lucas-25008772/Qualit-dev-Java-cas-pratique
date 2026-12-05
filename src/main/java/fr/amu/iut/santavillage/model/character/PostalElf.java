package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Worker;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Postal elf: works at the post office, sorting the letters sent to Santa.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class PostalElf extends Humanoid implements Worker {

    /**
     * Creates a postal elf.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public PostalElf(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean work() {
        return doWork();
    }

    @Override
    public String move() {
        return getName() + " hurries along with a bag of letters.";
    }

    @Override
    protected String sound() {
        return "Ding ding, mail!";
    }
}
