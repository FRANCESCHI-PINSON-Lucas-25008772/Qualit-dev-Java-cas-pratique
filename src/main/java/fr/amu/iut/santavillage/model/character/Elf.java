package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Entertainer;
import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.behavior.Prank;
import fr.amu.iut.santavillage.model.behavior.Worker;
import fr.amu.iut.santavillage.model.common.Gender;
import java.util.List;
import java.util.Objects;

/**
 * Santa's elf: works, has fun and is a fantastic being.
 * <p>
 * An elf sometimes becomes a prankster for a few turns. A prank cheers up the humanoids that are
 * not working and annoys the creatures.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Elf extends Humanoid implements Worker, Entertainer, Fantastic {

    /** Number of turns an elf stays a prankster. */
    public static final int PRANKSTER_DURATION = 3;
    /** Magic gained by a humanoid that is not working when it sees a prank. */
    public static final int PRANK_HUMANOID_GAIN = 2;
    /** Magic lost by a creature that sees a prank. */
    public static final int PRANK_CREATURE_LOSS = 2;

    private int pranksterTurnsLeft;

    /**
     * Creates an elf.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public Elf(String name, Gender gender, int age) {
        super(name, gender, age);
    }

    @Override
    public boolean work() {
        return doWork();
    }

    @Override
    public boolean haveFun() {
        return doActivity();
    }

    @Override
    public boolean behaveFantastically() {
        return doActivity();
    }

    @Override
    public String move() {
        return getName() + " trots around the workshop.";
    }

    @Override
    protected String sound() {
        return "Hee hee hee!";
    }

    /** Turns this elf into a prankster for {@value #PRANKSTER_DURATION} turns. */
    public void becomePrankster() {
        pranksterTurnsLeft = PRANKSTER_DURATION;
    }

    /**
     * Tells whether this elf is currently a prankster.
     *
     * @return {@code true} if prankster
     */
    public boolean isPrankster() {
        return pranksterTurnsLeft > 0;
    }

    /**
     * Plays a prank on the characters around (the elf itself is not affected).
     * <p>
     * Humanoids that are not working gain {@value #PRANK_HUMANOID_GAIN} magic, creatures lose
     * {@value #PRANK_CREATURE_LOSS}. The {@code switch} needs no {@code default}: {@link Character}
     * is sealed, so the compiler knows that {@code Humanoid} and {@code Creature} cover every case.
     *
     * @param prank     the prank played, not {@code null}
     * @param witnesses the characters seeing the prank, not {@code null}
     * @return a description of the prank, for display
     * @throws IllegalStateException if this elf is not a prankster
     */
    public String playPrank(Prank prank, List<? extends Character> witnesses) {
        Objects.requireNonNull(prank, "The prank is mandatory.");
        if (!isPrankster()) {
            throw new IllegalStateException(getName() + " is not a prankster.");
        }
        for (Character witness : witnesses) {
            if (witness != this) {
                switch (witness) {
                    case Humanoid humanoid -> {
                        if (!humanoid.isWorking()) {
                            humanoid.increaseMagic(PRANK_HUMANOID_GAIN);
                        }
                    }
                    case Creature creature -> creature.decreaseMagic(PRANK_CREATURE_LOSS);
                }
            }
        }
        return getName() + " plays a prank: " + prank.getLabel() + "!";
    }

    /** Ends the turn: the prankster period gets one turn shorter. */
    @Override
    public void newTurn() {
        super.newTurn();
        if (pranksterTurnsLeft > 0) {
            pranksterTurnsLeft--;
        }
    }

    @Override
    public String describe() {
        return super.describe() + (isPrankster() ? ", prankster" : "");
    }
}
