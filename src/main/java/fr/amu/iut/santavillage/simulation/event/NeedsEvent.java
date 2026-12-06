package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Makes some characters hungrier and more tired. An exhausted character falls asleep.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class NeedsEvent extends RandomEvent {

    /** Maximum hunger or fatigue added to one character in one turn. */
    public static final int MAX_INCREASE = 15;

    /**
     * Creates the event.
     *
     * @param probability the chance that one character is touched
     */
    public NeedsEvent(double probability) {
        super(probability);
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Character character : village.getAllCharacters()) {
            if (!draw(random)) {
                continue;
            }
            boolean wasStarving = character.isStarving();
            character.increaseHunger(random.nextInt(1, MAX_INCREASE + 1));
            character.increaseFatigue(random.nextInt(1, MAX_INCREASE + 1));
            if (character.isStarving() && !wasStarving) {
                events.add(character.getName() + " is starving.");
            }
            if (character.isExhausted() && !character.isResting()) {
                character.rest();
                events.add(character.getName() + " is exhausted and falls asleep.");
            }
        }
        return events;
    }
}
