package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.AgeCategory;
import fr.amu.iut.santavillage.model.werewolf.GreekRank;
import fr.amu.iut.santavillage.model.werewolf.Pack;
import fr.amu.iut.santavillage.model.werewolf.howl.AggressivenessHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.BelongingHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.DominationHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.Howl;
import fr.amu.iut.santavillage.model.werewolf.howl.SubmissionHowl;
import java.util.Objects;
import java.util.Optional;

/**
 * Werewolf: a fantastic creature living in a pack, or solitary.
 * <p>
 * Besides the common characteristics, a werewolf has an age category, a strength, a domination
 * factor (dominations done minus dominations suffered), a rank in its pack, a level, an impetuosity and
 * a pack. It is in the {@code character} package and not in {@code werewolf} because the subclasses of
 * a sealed class must be in the same package.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Werewolf extends Creature implements Fantastic {

    /** Maximum strength. */
    public static final int MAX_STRENGTH = 100;
    /** Percentage of strength kept when a werewolf becomes old. */
    public static final int OLD_STRENGTH_PERCENT = 80;

    private AgeCategory ageCategory;
    private int strength;
    private int dominationFactor;
    private GreekRank rank;
    private final int impetuosity;
    private Pack pack;
    private boolean humanForm;

    /**
     * Creates a solitary werewolf in wolf form.
     *
     * @param name        the name, neither {@code null} nor blank
     * @param gender      the gender, not {@code null}
     * @param age         the age in years, not negative
     * @param ageCategory the age category, not {@code null}
     * @param strength    the strength, from 1 to {@value #MAX_STRENGTH}
     * @param impetuosity how much it overestimates itself, in percent, from 0 to 100
     * @throws IllegalArgumentException if the strength or the impetuosity is out of range
     */
    public Werewolf(String name, Gender gender, int age, AgeCategory ageCategory, int strength, int impetuosity) {
        super(name, gender, age);
        if (strength < 1 || strength > MAX_STRENGTH) {
            throw new IllegalArgumentException("The strength must be between 1 and " + MAX_STRENGTH + ".");
        }
        if (impetuosity < 0 || impetuosity > 100) {
            throw new IllegalArgumentException("The impetuosity must be between 0 and 100.");
        }
        this.ageCategory = Objects.requireNonNull(ageCategory, "The age category is mandatory.");
        this.strength = strength;
        this.impetuosity = impetuosity;
    }

    /**
     * Creates an adult solitary werewolf of average strength (50) and impetuosity (20).
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     */
    public Werewolf(String name, Gender gender, int age) {
        this(name, gender, age, AgeCategory.ADULT, 50, 20);
    }

    @Override
    public boolean behaveFantastically() {
        return doActivity();
    }

    @Override
    public String move() {
        return getName() + (humanForm ? " walks like a human." : " prowls on all fours.");
    }

    @Override
    protected String sound() {
        return "Aoooooh!";
    }

    /**
     * Computes the level: the subjective quality of the werewolf.
     * <p>
     * level = strength x (weight of the age category) / 100 + domination factor + rank bonus, where the
     * rank bonus is 23 for alpha down to 0 for omega (0 for a solitary werewolf).
     *
     * @return the level
     */
    public int level() {
        int rankBonus = rank == null ? 0 : GreekRank.OMEGA.ordinal() - rank.ordinal();
        return strength * ageCategory.getLevelPercent() / 100 + dominationFactor + rankBonus;
    }

    /**
     * Tells whether this werewolf thinks it is strong enough to dominate another one. Its impetuosity
     * makes it overestimate its own strength.
     *
     * @param other the werewolf it would like to dominate
     * @return {@code true} if the other one's strength is at most this strength increased by the impetuosity
     */
    public boolean considersBeatable(Werewolf other) {
        return other.strength * 100 <= strength * (100 + impetuosity);
    }

    /**
     * Howls to express its belonging to its pack.
     *
     * @return the howl
     */
    public BelongingHowl howl() {
        return new BelongingHowl(this, false);
    }

    /**
     * Tells whether the werewolf can hear a howl: not while resting, nor in human form.
     *
     * @return {@code true} if it can hear
     */
    public boolean canHear() {
        return !isResting() && !humanForm;
    }

    /**
     * Hears a howl and possibly answers it.
     * <p>
     * Only a belonging howl from its own pack is answered, with a belonging howl marked as an answer,
     * which nobody answers. The {@code switch} on the sealed {@link Howl} lists every kind of howl:
     * without {@code default}, the compiler checks that no kind is forgotten.
     *
     * @param howl the howl heard, not {@code null}
     * @return the answer, or empty if there is none
     */
    public Optional<Howl> hear(Howl howl) {
        if (!canHear() || howl.emitter() == this) {
            return Optional.empty();
        }
        return switch (howl) {
            case BelongingHowl belonging -> {
                boolean samePack = pack != null && belonging.emitter().getPack() == pack;
                yield samePack && !belonging.response() ? Optional.of(new BelongingHowl(this, true)) : Optional.empty();
            }
            case DominationHowl domination -> Optional.empty();
            case SubmissionHowl submission -> Optional.empty();
            case AggressivenessHowl aggressiveness -> Optional.empty();
        };
    }

    /** Leaves its pack and becomes solitary. Does nothing if already solitary. */
    public void leavePack() {
        if (pack != null) {
            pack.remove(this);
        }
    }

    /** Transforms into a human. */
    public void transformIntoHuman() {
        humanForm = true;
    }

    /** Takes back its wolf form. */
    public void transformIntoWolf() {
        humanForm = false;
    }

    /**
     * Tells whether the werewolf may go where humanoids go: only in human form and solitary
     * (this is the "condition" of the subject).
     *
     * @return {@code true} if it can pass for a human
     */
    public boolean canPassAsHuman() {
        return humanForm && pack == null;
    }

    /** Grows older: changes to the next age category; becoming old reduces the strength. */
    public void growOlder() {
        AgeCategory next = ageCategory.next();
        if (next == AgeCategory.OLD && ageCategory != AgeCategory.OLD) {
            strength = Math.max(1, strength * OLD_STRENGTH_PERCENT / 100);
        }
        ageCategory = next;
    }

    /** Records a domination done: the domination factor increases. */
    public void dominate() {
        dominationFactor++;
    }

    /** Records a domination suffered or an aggression: the domination factor decreases. */
    public void submit() {
        dominationFactor--;
    }

    /**
     * Describes the werewolf, with its pack characteristics.
     *
     * @return the description
     */
    @Override
    public String describe() {
        return super.describe() + String.format(" | %s, strength %d, domination %d, rank %s, level %d,"
                        + " impetuosity %d%%, %s%s",
                ageCategory, strength, dominationFactor, rank == null ? "-" : String.valueOf(rank.getSymbol()),
                level(), impetuosity, pack == null ? "solitary" : pack.getName(), humanForm ? ", human form" : "");
    }

    /**
     * Gives the age category.
     *
     * @return the age category
     */
    public AgeCategory getAgeCategory() {
        return ageCategory;
    }

    /**
     * Tells whether the werewolf is an adult.
     *
     * @return {@code true} for the ADULT category
     */
    public boolean isAdult() {
        return ageCategory == AgeCategory.ADULT;
    }

    /**
     * Gives the strength.
     *
     * @return the strength
     */
    public int getStrength() {
        return strength;
    }

    /**
     * Gives the domination factor.
     *
     * @return dominations done minus dominations suffered
     */
    public int getDominationFactor() {
        return dominationFactor;
    }

    /**
     * Gives the rank.
     *
     * @return the rank, or {@code null} for a solitary werewolf
     */
    public GreekRank getRank() {
        return rank;
    }

    /**
     * Changes the rank. Used by the pack, which manages the hierarchy.
     *
     * @param rank the new rank, {@code null} when leaving the pack
     */
    public void setRank(GreekRank rank) {
        this.rank = rank;
    }

    /**
     * Gives the impetuosity.
     *
     * @return the impetuosity, in percent
     */
    public int getImpetuosity() {
        return impetuosity;
    }

    /**
     * Gives the pack.
     *
     * @return the pack, or {@code null} if solitary
     */
    public Pack getPack() {
        return pack;
    }

    /**
     * Changes the pack. Used by the pack when it adds or removes a member.
     *
     * @param pack the new pack, {@code null} to become solitary
     */
    public void setPack(Pack pack) {
        this.pack = pack;
    }

    /**
     * Tells whether the werewolf has no pack.
     *
     * @return {@code true} if solitary
     */
    public boolean isSolitary() {
        return pack == null;
    }

    /**
     * Tells whether the werewolf is in human form.
     *
     * @return {@code true} in human form
     */
    public boolean isHumanForm() {
        return humanForm;
    }
}
