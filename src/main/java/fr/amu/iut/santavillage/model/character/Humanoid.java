package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Gender;

/**
 * Human-like character: elf, postal elf, Christmas fairy or visiting child.
 * <p>
 * A humanoid remembers whether it worked during the current turn, because pranks only cheer up
 * the humanoids that are not working.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public abstract sealed class Humanoid extends Character
        permits Elf, PostalElf, ChristmasFairy, VisitingChild {

    private boolean working;

    /**
     * Creates a humanoid.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    protected Humanoid(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    /**
     * Tells whether the humanoid worked during this turn.
     *
     * @return {@code true} if working
     */
    public boolean isWorking() {
        return working;
    }

    /** Resets the per-turn state: the humanoid is no longer noisy nor working. */
    @Override
    public void newTurn() {
        super.newTurn();
        working = false;
    }

    /**
     * Works if possible: same effects as any activity, and the humanoid is working for this turn.
     *
     * @return {@code true} if the work was done
     */
    protected boolean doWork() {
        boolean done = doActivity();
        if (done) {
            working = true;
        }
        return done;
    }
}
