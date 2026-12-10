package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.building.Storehouse;
import fr.amu.iut.santavillage.model.food.Food;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Delivers food to the storehouses: each kind of food of each storehouse may be restocked.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class RestockEvent extends RandomEvent {

    /** Maximum quantity of one food delivered in one turn. */
    public static final int MAX_DELIVERY = 10;

    /**
     * Creates the event.
     *
     * @param probability the chance that one food of one storehouse is restocked
     */
    public RestockEvent(double probability) {
        super(probability);
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Building building : village.getBuildings()) {
            if (building instanceof Storehouse storehouse) {
                for (Food food : Food.values()) {
                    if (draw(random)) {
                        int added = storehouse.add(food, random.nextInt(1, MAX_DELIVERY + 1));
                        if (added > 0) {
                            events.add(added + " x " + food + " delivered to " + storehouse.getName() + ".");
                        }
                    }
                }
            }
        }
        return events;
    }
}
