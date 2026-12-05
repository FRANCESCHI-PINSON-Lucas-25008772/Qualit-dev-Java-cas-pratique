package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Entertainer;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Child visiting the village: has fun wherever it goes, and its Christmas magic counts double
 * in the village total.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class VisitingChild extends Humanoid implements Entertainer {

    /** Factor applied to the magic of a child in the village total. */
    public static final int MAGIC_FACTOR = 2;

    /**
     * Creates a visiting child.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public VisitingChild(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean haveFun() {
        return doActivity();
    }

    /**
     * Gives the magic counted for the village: twice the magic of the child.
     *
     * @return {@value #MAGIC_FACTOR} times the magic
     */
    @Override
    public int effectiveMagic() {
        return MAGIC_FACTOR * getMagic();
    }

    @Override
    public String move() {
        return getName() + " runs everywhere, wide-eyed.";
    }

    @Override
    protected String sound() {
        return "Wow, look at that!";
    }
}
