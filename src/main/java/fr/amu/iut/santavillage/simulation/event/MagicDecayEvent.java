package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Neglected characters lose Christmas magic: a starving or exhausted character, or one living in a very
 * dirty building, loses some magic each turn for each of these troubles. This is what Santa must fight
 * against, by sending characters to eat or rest and by maintaining the buildings.
 *
 * @author Kalvin Duran
 * @version 1.0
 */
public final class MagicDecayEvent implements VillageEvent {

    private final int decay;

    /**
     * Creates the event.
     *
     * @param decay the magic lost per trouble and per turn, not negative
     * @throws IllegalArgumentException if the decay is negative
     */
    public MagicDecayEvent(int decay) {
        if (decay < 0) {
            throw new IllegalArgumentException("The decay cannot be negative.");
        }
        this.decay = decay;
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        for (Building building : village.getBuildings()) {
            boolean dirty = building.getCleanliness() == Cleanliness.BAD;
            for (Character character : building.getCharacters()) {
                int troubles = (character.isStarving() ? 1 : 0) + (character.isExhausted() ? 1 : 0)
                        + (dirty ? 1 : 0);
                character.decreaseMagic(troubles * decay);
            }
        }
        return List.of();
    }
}
