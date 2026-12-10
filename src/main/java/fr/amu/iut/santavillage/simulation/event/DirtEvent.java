package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Makes some buildings dirtier. Occupied buildings get dirty twice as often.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class DirtEvent extends RandomEvent {

    /**
     * Creates the event.
     *
     * @param probability the chance that one empty building gets dirtier
     */
    public DirtEvent(double probability) {
        super(probability);
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Building building : village.getBuildings()) {
            boolean dirtier = draw(random) || !building.isEmpty() && draw(random);
            if (dirtier) {
                Cleanliness before = building.getCleanliness();
                building.getDirty();
                if (building.getCleanliness() == Cleanliness.BAD && before != Cleanliness.BAD) {
                    events.add(building.getName() + " is now very dirty.");
                }
            }
        }
        return events;
    }
}
