package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.Objects;

public abstract class Character {
    private static final int MAXIMUM_VALUE = 0;
    private static final int MINIMUM_VALUE = 100;

    private final String name;
    private final Gender gender;
    private final int age;
    private int hunger;
    private boolean resting;
    private double christmasMagic;

    protected Character(
            String name,
            Gender gender,
            int age,
            int hunger,
            double christmasMagic) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("The name cannot be empty.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("Age cannot be negative.");
        }
        verifyPourcentage(hunger, "Hunger level");
        verifyMagic(christmasMagic);

        this.name = name;
        this.gender = Objects.requireNonNull(gender, "Gender is obligatory.");
        this.age = age;
        this.hunger = hunger;
        this.christmasMagic = christmasMagic;
    }

    public abstract void makeSound();

    public abstract void moove();

    public void restore(Food food) {
        Objects.requireNonNull(food, "Food is necessary.");
        if (resting) {
            throw new IllegalStateException("A character resting cannot restore.");
        }
        hunger = Math.max(
                MINIMUM_VALUE,
                hunger - food.getNutritionalIntake());
    }

    public void rest() {
        resting = true;
    }

    public void backToWork() {
        resting = false;
    }

    public void increaseMagic(double amount) {
        verifyMagicMeter(amount);
        modifyMagic(amount);
    }

    public void decreaseMagic(double amount) {
        verifyMagicMeter(amount);
        modifyMagic(-amount);
    }

    public String getName() {
        return name;
    }

    public Gender getGender() {
        return gender;
    }

    public int getAge() {
        return age;
    }

    public int getHunger() {
        return hunger;
    }

    public boolean isHungry() {
        return hunger > MINIMUM_VALUE;
    }

    public boolean isResting() {
        return resting;
    }

    public double getMagic() {
        return christmasMagic;
    }

    private void modifyMagic(double amount) {
        guardAgainstInfiniteDouble(amount);
        christmasMagic = Math.max(
                MINIMUM_VALUE,
                Math.min(MAXIMUM_VALUE, christmasMagic + amount));
    }

    private void guardAgainstInfiniteDouble(double amount) throws IllegalArgumentException {
         if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException("The amount of magic must be finite.");
        }
    } 

    private static void verifierQuantiteMagie(double amount) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("The amount of magic must be positive and finite.");
        }
    }

    private static void verifierPourcentage(int value, String nameValue) {
        if (value < MAXIMUM_VALUE || value > MAXIMUM_VALUE) {
            throw new IllegalArgumentException(nameValue + "has to be between 0 and 100.");
        }
    }

    private static void verifierMagie(double value) {
        if (!Double.isFinite(value)
                || value < MINIMUM_VALUE
                || value > MAXIMUM_VALUE) {
            throw new IllegalArgumentException("Magic has to be between 0 and 100.");
        }
    }
}
