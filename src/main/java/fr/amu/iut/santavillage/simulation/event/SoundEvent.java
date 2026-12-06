package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Makes some awake characters emit their sound. A noisy character attracts the creatures.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class SoundEvent extends RandomEvent {

    /**
     * Creates the event.
     *
     * @param probability the chance that one awake character makes its sound
     */
    public SoundEvent(double probability) {
        super(probability);
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Character character : village.getAllCharacters()) {
            if (!character.isResting() && draw(random)) {
                events.add(character.makeSound());
            }
        }
        return events;
    }
}
