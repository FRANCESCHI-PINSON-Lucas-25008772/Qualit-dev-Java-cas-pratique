package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.exception.FoodOutOfStockException;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.Objects;
import java.util.Optional;

/**
 * Candy shop: every character can come and eat, with the food of a storehouse.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class CandyShop extends Building {

    private final Storehouse storehouse;

    /**
     * Creates a candy shop.
     *
     * @param name       the name, neither {@code null} nor blank
     * @param surface    the surface in square metres, strictly positive
     * @param capacity   the maximum number of characters, not negative
     * @param storehouse the storehouse the food comes from, not {@code null}
     */
    public CandyShop(String name, int surface, int capacity, Storehouse storehouse) {
        super(name, surface, capacity, false);
        this.storehouse = Objects.requireNonNull(storehouse, "The storehouse is mandatory.");
    }

    /**
     * Accepts every character.
     *
     * @param character the character
     * @return always {@code true}
     */
    @Override
    public boolean accepts(Character character) {
        return true;
    }

    /**
     * Feeds a hungry, awake character with some food from the storehouse, if there is any left.
     *
     * @param character the occupant
     */
    @Override
    protected void applyActivity(Character character) {
        if (character.isResting() || character.getHunger() == 0) {
            return;
        }
        Optional<Food> food = storehouse.findAvailableFood();
        if (food.isPresent()) {
            try {
                storehouse.take(food.get());
                character.eat(food.get());
            } catch (FoodOutOfStockException e) {
                // Another thread took the last portion in the meantime: the character eats next turn.
                return;
            }
        }
    }
}
