package fr.amu.iut.santavillage.simulation.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.CandyShop;
import fr.amu.iut.santavillage.model.building.Enclosure;
import fr.amu.iut.santavillage.model.building.Storehouse;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.PostalElf;
import fr.amu.iut.santavillage.model.character.Reindeer;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FuneralEncounterEventTest {

    private Village village;
    private CandyShop candyShop;
    private Elf elf;
    private PostalElf postalElf;

    @BeforeEach
    void setUp() throws VillageException {
        village = new Village(1000, 100);
        Storehouse storehouse = new Storehouse("Storehouse");
        candyShop = new CandyShop("Candy shop", 40, 10, storehouse);
        village.addBuilding(storehouse);
        village.addBuilding(candyShop);
        elf = new Elf("Pippin", Gender.MALE, 120);
        postalElf = new PostalElf("Hermes", Gender.MALE, 200);
        candyShop.addCharacter(elf);
        candyShop.addCharacter(postalElf);
    }

    @Test
    @DisplayName("Sans créature, personne n'est dévoré")
    void noCreature_nobodyDevoured() {
        assertTrue(new FuneralEncounterEvent(1).happen(village, new Random(1)).isEmpty());
        assertEquals(2, candyShop.getNumberOfCharacters());
    }

    @Test
    @DisplayName("Un humanoïde est dévoré et les témoins perdent beaucoup de magie")
    void creature_devoursHumanoid_witnessesLoseMagic() throws VillageException {
        candyShop.addCharacter(new Werewolf("Fenrir", Gender.MALE, 30));
        List<String> events = new FuneralEncounterEvent(1).happen(village, new Random(1));
        assertEquals(1, events.size());
        assertEquals(2, candyShop.getNumberOfCharacters());
        Character survivor = candyShop.getCharacters().contains(elf) ? elf : postalElf;
        assertEquals(Character.INITIAL_MAGIC - FuneralEncounterEvent.WITNESS_MAGIC_LOSS, survivor.getMagic());
    }

    @Test
    @DisplayName("Une créature qui dort ne chasse pas")
    void restingCreature_doesNotHunt() throws VillageException {
        Reindeer reindeer = new Reindeer("Rudolph", Gender.MALE, 8);
        candyShop.addCharacter(reindeer);
        reindeer.rest();
        assertTrue(new FuneralEncounterEvent(1).happen(village, new Random(1)).isEmpty());
    }

    @Test
    @DisplayName("Les lycanthropes ne se dévorent pas entre eux")
    void werewolves_doNotKillEachOther() throws VillageException {
        Enclosure enclosure = new Enclosure("Enclosure", 100, 10, true);
        village.addBuilding(enclosure);
        enclosure.addCharacter(new Werewolf("Fenrir", Gender.MALE, 30));
        enclosure.addCharacter(new Werewolf("Luna", Gender.FEMALE, 30));
        candyShop.removeCharacter(elf);
        candyShop.removeCharacter(postalElf);
        assertTrue(new FuneralEncounterEvent(1).happen(village, new Random(1)).isEmpty());
        assertEquals(2, enclosure.getNumberOfCharacters());
    }

    @Test
    @DisplayName("Les humanoïdes qui se reposent sont les proies favorites, puis les bruyants")
    void weight_restingThenNoisy() {
        assertEquals(1, FuneralEncounterEvent.weight(elf));
        elf.makeSound();
        assertEquals(FuneralEncounterEvent.NOISY_WEIGHT, FuneralEncounterEvent.weight(elf));
        elf.rest();
        assertEquals(FuneralEncounterEvent.RESTING_WEIGHT, FuneralEncounterEvent.weight(elf));
        assertFalse(postalElf.isResting());
    }
}
