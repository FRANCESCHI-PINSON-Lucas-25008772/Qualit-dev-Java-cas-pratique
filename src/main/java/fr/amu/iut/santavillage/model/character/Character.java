package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.Objects;

/**
 * Any character living in Santa's village.
 * <p>
 * The hierarchy is sealed: a character is either a {@link Humanoid} or a {@link Creature}, and the
 * compiler knows every possible subclass (useful for exhaustive {@code switch}).
 * <p>
 * Hunger, fatigue and Christmas magic are gauges kept between {@value #MIN_GAUGE} and
 * {@value #MAX_GAUGE}: 0 hunger means full, 100 fatigue means exhausted.
 * <p>
 * Design: {@link #makeSound()} is a Template Method, the fixed part (marking the character as noisy)
 * is here and the variable part ({@link #sound()}) is given by each subclass.
 *
 * @author Mathis Lauriol-Torcq, Ombeline Chaud
 * @version 1.0
 */
public abstract sealed class Character permits Humanoid, Creature {

    /** Lowest value of a gauge. */
    public static final int MIN_GAUGE = 0;
    /** Highest value of a gauge. */
    public static final int MAX_GAUGE = 100;
    /** Christmas magic of a new character. */
    public static final int INITIAL_MAGIC = 50;
    /** Magic gained each time a character performs one of its own activities. */
    public static final int ACTIVITY_MAGIC_GAIN = 3;
    /** Fatigue added by an activity. */
    public static final int ACTIVITY_FATIGUE_COST = 4;
    /** Hunger added by an activity. */
    public static final int ACTIVITY_HUNGER_COST = 3;
    /** From this fatigue on, the character is too tired to do any activity. */
    public static final int EXHAUSTED_THRESHOLD = 90;
    /** From this hunger on, the character is starving. */
    public static final int STARVING_THRESHOLD = 80;

    private final String name;
    private final Gender gender;
    private final int age;
    private int hunger;
    private int fatigue;
    private int magic;
    private boolean resting;
    private boolean noisy;

    /**
     * Creates a well-fed, rested and awake character with the initial amount of magic.
     *
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age in years, not negative
     * @throws IllegalArgumentException if the name is blank or the age is negative
     * @throws NullPointerException     if the name or the gender is {@code null}
     */
    protected Character(String name, Gender gender, int age) {
        Objects.requireNonNull(name, "The name is mandatory.");
        if (name.isBlank()) {
            throw new IllegalArgumentException("The name cannot be blank.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("The age cannot be negative.");
        }
        this.name = name;
        this.gender = Objects.requireNonNull(gender, "The gender is mandatory.");
        this.age = age;
        this.magic = INITIAL_MAGIC;
    }

    /**
     * Makes the character emit its sound; the character is then noisy until the next turn.
     *
     * @return the sound, for display
     */
    public final String makeSound() {
        noisy = true;
        return name + ": " + sound();
    }

    /**
     * Describes how the character moves.
     *
     * @return a short description of the move, for display
     */
    public abstract String move();

    /**
     * Gives the sound specific to this kind of character.
     *
     * @return the sound, without the name of the character
     */
    protected abstract String sound();

    /**
     * Eats some food, which lowers the hunger by its nutritional value.
     *
     * @param food the food to eat, not {@code null}
     * @throws IllegalStateException if the character is resting
     */
    public void eat(Food food) {
        Objects.requireNonNull(food, "The food is mandatory.");
        if (resting) {
            throw new IllegalStateException(name + " is resting and cannot eat.");
        }
        hunger = clamp(hunger - food.getNutritionalValue());
    }

    /** Starts resting: a resting character does no activity and cannot eat. */
    public void rest() {
        resting = true;
    }

    /** Stops resting and becomes active again. */
    public void wakeUp() {
        resting = false;
    }

    /**
     * Raises the Christmas magic, without going above {@value #MAX_GAUGE}.
     *
     * @param amount the amount to add, not negative
     * @throws IllegalArgumentException if the amount is negative
     */
    public void increaseMagic(int amount) {
        magic = clamp(magic + checkAmount(amount));
    }

    /**
     * Lowers the Christmas magic, without going under {@value #MIN_GAUGE}.
     *
     * @param amount the amount to remove, not negative
     * @throws IllegalArgumentException if the amount is negative
     */
    public void decreaseMagic(int amount) {
        magic = clamp(magic - checkAmount(amount));
    }

    /**
     * Makes the character hungrier.
     *
     * @param amount the amount of hunger to add, not negative
     * @throws IllegalArgumentException if the amount is negative
     */
    public void increaseHunger(int amount) {
        hunger = clamp(hunger + checkAmount(amount));
    }

    /**
     * Makes the character more tired.
     *
     * @param amount the amount of fatigue to add, not negative
     * @throws IllegalArgumentException if the amount is negative
     */
    public void increaseFatigue(int amount) {
        fatigue = clamp(fatigue + checkAmount(amount));
    }

    /**
     * Lowers the fatigue; once fully rested, a resting character wakes up.
     *
     * @param amount the amount of fatigue to remove, not negative
     * @throws IllegalArgumentException if the amount is negative
     */
    public void recover(int amount) {
        fatigue = clamp(fatigue - checkAmount(amount));
        if (fatigue == MIN_GAUGE) {
            wakeUp();
        }
    }

    /** Resets what only lasts one turn (being noisy). Called by the simulation at each new turn. */
    public void newTurn() {
        noisy = false;
    }

    /**
     * Gives the magic this character brings to the village total.
     *
     * @return the magic counted for the village, by default the magic itself
     */
    public int effectiveMagic() {
        return magic;
    }

    /**
     * Describes all the characteristics of the character on one line.
     *
     * @return the description
     */
    public String describe() {
        return String.format("%s (%s, %s, %d y.o.) hunger %d, fatigue %d, magic %d%s",
                name, getClass().getSimpleName(), gender, age, hunger, fatigue, magic,
                resting ? ", resting" : "");
    }

    /**
     * Returns the description of the character.
     *
     * @return the same text as {@link #describe()}
     */
    @Override
    public String toString() {
        return describe();
    }

    /**
     * Performs one of the character's own activities (work, fun, fantastic behaviour).
     * <p>
     * A resting or exhausted character does nothing. Otherwise the activity raises the magic,
     * the fatigue and the hunger.
     *
     * @return {@code true} if the activity was performed
     */
    protected boolean doActivity() {
        if (resting || isExhausted()) {
            return false;
        }
        increaseMagic(ACTIVITY_MAGIC_GAIN);
        increaseFatigue(ACTIVITY_FATIGUE_COST);
        increaseHunger(ACTIVITY_HUNGER_COST);
        return true;
    }

    /**
     * Gives the name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gives the gender.
     *
     * @return the gender
     */
    public Gender getGender() {
        return gender;
    }

    /**
     * Gives the age.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Gives the hunger.
     *
     * @return the hunger, from 0 (full) to 100 (starving)
     */
    public int getHunger() {
        return hunger;
    }

    /**
     * Gives the fatigue.
     *
     * @return the fatigue, from 0 (rested) to 100 (exhausted)
     */
    public int getFatigue() {
        return fatigue;
    }

    /**
     * Gives the Christmas magic.
     *
     * @return the magic, from 0 to 100
     */
    public int getMagic() {
        return magic;
    }

    /**
     * Tells whether the character is resting.
     *
     * @return {@code true} if resting
     */
    public boolean isResting() {
        return resting;
    }

    /**
     * Tells whether the character made a sound during this turn.
     *
     * @return {@code true} if noisy
     */
    public boolean isNoisy() {
        return noisy;
    }

    /**
     * Tells whether the character is too tired to do any activity.
     *
     * @return {@code true} if the fatigue reached {@value #EXHAUSTED_THRESHOLD}
     */
    public boolean isExhausted() {
        return fatigue >= EXHAUSTED_THRESHOLD;
    }

    /**
     * Tells whether the character is starving.
     *
     * @return {@code true} if the hunger reached {@value #STARVING_THRESHOLD}
     */
    public boolean isStarving() {
        return hunger >= STARVING_THRESHOLD;
    }

    private static int clamp(int value) {
        return Math.max(MIN_GAUGE, Math.min(MAX_GAUGE, value));
    }

    private static int checkAmount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("The amount cannot be negative.");
        }
        return amount;
    }
}
