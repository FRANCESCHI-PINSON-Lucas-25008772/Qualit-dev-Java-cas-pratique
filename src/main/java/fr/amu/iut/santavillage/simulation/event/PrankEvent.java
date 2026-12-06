package fr.amu.iut.santavillage.simulation.event;

import fr.amu.iut.santavillage.model.behavior.Prank;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Turns some elves into pranksters; every prankster then plays a random prank in its building.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class PrankEvent extends RandomEvent {

    /**
     * Creates the event.
     *
     * @param probability the chance that one elf becomes a prankster
     */
    public PrankEvent(double probability) {
        super(probability);
    }

    @Override
    public List<String> happen(Village village, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        Prank[] pranks = Prank.values();
        for (Building building : village.getBuildings()) {
            List<Character> witnesses = building.getCharacters();
            for (Character character : witnesses) {
                if (character instanceof Elf elf && !elf.isResting()) {
                    if (!elf.isPrankster() && draw(random)) {
                        elf.becomePrankster();
                    }
                    if (elf.isPrankster()) {
                        events.add(elf.playPrank(pranks[random.nextInt(pranks.length)], witnesses));
                    }
                }
            }
        }
        return events;
    }
}
