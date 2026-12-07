package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Creature;
import fr.amu.iut.santavillage.model.character.Humanoid;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Funeral encounters: an awake creature sharing a building with humanoids may devour one of them.
 * <p>
 * Resting humanoids are the easiest preys, noisy ones come next. Werewolves are the most dangerous
 * predators, all the more since in human form they can go where humanoids go. The humanoids who
 * witness the scene lose a lot of Christmas magic. Werewolves never kill each other.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class FuneralEncounterEvent extends RandomEvent {

    /** Magic lost by every humanoid witnessing a funeral encounter. */
    public static final int WITNESS_MAGIC_LOSS = 25;
    /** How much more likely a werewolf attacks than another creature. */
    public static final double WEREWOLF_FACTOR = 2.0;
    /** Weight of a resting humanoid when the prey is chosen. */
    public static final int RESTING_WEIGHT = 4;
    /** Weight of a noisy humanoid when the prey is chosen. */
    public static final int NOISY_WEIGHT = 2;

    /**
     * Creates the event.
     *
     * @param probability the chance that one creature (other than a werewolf) attacks during a turn
     */
    public FuneralEncounterEvent(double probability) {
        super(probability);
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Building building : village.getBuildings()) {
            for (Character occupant : List.copyOf(building.getCharacters())) {
                if (occupant instanceof Creature predator && !predator.isResting()
                        && building.getCharacters().contains(predator) && attacks(predator, random)) {
                    devour(predator, building, random).ifPresent(events::add);
                }
            }
        }
        return events;
    }

    private boolean attacks(Creature predator, RandomGenerator random) {
        double chance = getProbability() * (predator instanceof Werewolf ? WEREWOLF_FACTOR : 1);
        return random.nextDouble() < chance;
    }

    private Optional<String> devour(Creature predator, Building building, RandomGenerator random) {
        List<Humanoid> preys = new ArrayList<>();
        int totalWeight = 0;
        for (Character character : building.getCharacters()) {
            if (character instanceof Humanoid humanoid) {
                preys.add(humanoid);
                totalWeight += weight(humanoid);
            }
        }
        if (preys.isEmpty()) {
            return Optional.empty();
        }
        int drawn = random.nextInt(totalWeight);
        Humanoid prey = preys.get(0);
        for (Humanoid candidate : preys) {
            drawn -= weight(candidate);
            if (drawn < 0) {
                prey = candidate;
                break;
            }
        }
        building.removeCharacter(prey);
        for (Character witness : building.getCharacters()) {
            if (witness instanceof Humanoid) {
                witness.decreaseMagic(WITNESS_MAGIC_LOSS);
            }
        }
        return Optional.of(predator.getName() + " devoured " + prey.getName() + " in "
                + building.getName() + "!");
    }

    /**
     * Gives the weight of a prey: resting humanoids are attacked more, noisy ones a bit more.
     *
     * @param humanoid the possible prey
     * @return its weight, at least 1
     */
    static int weight(Humanoid humanoid) {
        if (humanoid.isResting()) {
            return RESTING_WEIGHT;
        }
        return humanoid.isNoisy() ? NOISY_WEIGHT : 1;
    }
}
