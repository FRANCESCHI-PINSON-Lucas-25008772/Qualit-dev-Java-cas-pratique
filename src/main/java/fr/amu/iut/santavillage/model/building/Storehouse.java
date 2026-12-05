package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.exception.FoodOutOfStockException;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Storehouse: cannot host any character, stores limited quantities of each kind of food and never
 * needs maintenance.
 * <p>
 * The stock is an {@link EnumMap}: a map whose keys are the constants of an enum, stored in a simple
 * array (fast and ordered like the enum). The methods are {@code synchronized} because the simulation
 * may refill the storehouse while a candy shop takes food from it, from another thread.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Storehouse extends NonOccupiableBuilding {

    /** Maximum quantity of each kind of food. */
    public static final int MAX_PER_FOOD = 50;
    /** Surface of a storehouse. */
    public static final int SURFACE = 30;

    private final Map<Food, Integer> stock = new EnumMap<>(Food.class);

    /**
     * Creates an empty storehouse.
     *
     * @param name the name, neither {@code null} nor blank
     */
    public Storehouse(String name) {
        super(name, SURFACE);
        for (Food food : Food.values()) {
            stock.put(food, 0);
        }
    }

    /**
     * Adds some food, without going above {@value #MAX_PER_FOOD}.
     *
     * @param food     the kind of food, not {@code null}
     * @param quantity the quantity to add, not negative
     * @return the quantity actually added
     * @throws IllegalArgumentException if the quantity is negative
     */
    public synchronized int add(Food food, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("The quantity cannot be negative.");
        }
        int current = stock.get(food);
        int added = Math.min(quantity, MAX_PER_FOOD - current);
        stock.put(food, current + added);
        return added;
    }

    /**
     * Takes one portion of food.
     *
     * @param food the kind of food, not {@code null}
     * @throws FoodOutOfStockException if there is none left
     */
    public synchronized void take(Food food) throws FoodOutOfStockException {
        int current = stock.get(food);
        if (current == 0) {
            throw new FoodOutOfStockException("No more " + food + " in " + getName() + ".");
        }
        stock.put(food, current - 1);
    }

    /**
     * Gives the quantity of a kind of food.
     *
     * @param food the kind of food
     * @return the quantity in stock
     */
    public synchronized int getQuantity(Food food) {
        return stock.get(food);
    }

    /**
     * Finds a kind of food that is still in stock.
     *
     * @return the first food in stock (in the order of {@link Food}), or empty if there is nothing left
     */
    public synchronized Optional<Food> findAvailableFood() {
        for (Map.Entry<Food, Integer> entry : stock.entrySet()) {
            if (entry.getValue() > 0) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    /**
     * A storehouse never needs maintenance.
     *
     * @return always {@code false}
     */
    @Override
    public boolean needsMaintenance() {
        return false;
    }

    /** A storehouse never gets dirty: does nothing. */
    @Override
    public void getDirty() {
        // Never dirty (subject: a storehouse does not need maintenance).
    }

    @Override
    public synchronized String showBuilding() {
        return super.showBuilding() + "\n stock: " + stock;
    }
}
