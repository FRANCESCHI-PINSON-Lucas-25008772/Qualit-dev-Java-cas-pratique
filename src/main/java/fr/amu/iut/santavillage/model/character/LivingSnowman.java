package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Living snowman: a fantastic being that melts if it stays indoors for too long.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class LivingSnowman extends Creature implements Fantastic {

    /** Number of consecutive turns indoors after which the snowman melts. */
    public static final int MELT_THRESHOLD = 6;

    private int turnsIndoors;

    /**
     * Creates a living snowman.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public LivingSnowman(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean behaveFantastically() {
        return doActivity();
    }

    /** Spends one more turn in a closed building. */
    public void stayIndoors() {
        turnsIndoors++;
    }

    /** Spends a turn in the open air: the snowman cools down again. */
    public void stayOutdoors() {
        turnsIndoors = 0;
    }

    /**
     * Tells whether the snowman has melted.
     *
     * @return {@code true} after {@value #MELT_THRESHOLD} consecutive turns indoors
     */
    public boolean isMelted() {
        return turnsIndoors >= MELT_THRESHOLD;
    }

    /**
     * Gives the number of consecutive turns spent indoors.
     *
     * @return the number of turns
     */
    public int getTurnsIndoors() {
        return turnsIndoors;
    }

    @Override
    public String move() {
        return getName() + " slides on the ice.";
    }

    @Override
    protected String sound() {
        return "Brrr!";
    }
}
