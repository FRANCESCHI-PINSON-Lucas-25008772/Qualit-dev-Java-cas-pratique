package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.village.Village;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Something that may happen to the village during a turn.
 * <p>
 * Design: Strategy. The simulation only knows this interface and runs every event the same way, so a
 * new kind of event can be added without changing the simulation.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
@FunctionalInterface
public interface VillageEvent {

    /**
     * Applies the event to the village.
     *
     * @param village the village, not {@code null}
     * @param random  the source of randomness, not {@code null}
     * @return what happened worth telling the user, possibly empty
     */
    List<String> happen(Village village, RandomGenerator random);
}
