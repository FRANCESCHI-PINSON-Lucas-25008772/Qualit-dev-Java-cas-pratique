package fr.amu.iut.santavillage.simulation.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Playground;
import fr.amu.iut.santavillage.model.building.Storehouse;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.ChristmasFairy;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EventsTest {

    private final RandomGenerator random = new Random(42);
    private Village village;
    private Workshop workshop;
    private Elf elf;
    private ChristmasFairy fairy;

    @BeforeEach
    void setUp() throws VillageException {
        village = new Village(1000, 100);
        workshop = new Workshop("Workshop", 50, 10);
        village.addBuilding(workshop);
        elf = new Elf("Pippin", Gender.MALE, 120);
        fairy = new ChristmasFairy("Clochette", Gender.FEMALE, 90);
        workshop.addCharacter(elf);
        workshop.addCharacter(fairy);
    }

    @Test
    @DisplayName("Une probabilité hors de [0, 1] est refusée")
    void probability_outOfRange_refused() {
        assertThrows(IllegalArgumentException.class, () -> new NeedsEvent(1.5));
        assertThrows(IllegalArgumentException.class, () -> new SoundEvent(-0.1));
    }

    @Test
    @DisplayName("Avec une probabilité nulle, rien ne se passe")
    void zeroProbability_nothingHappens() {
        assertTrue(new NeedsEvent(0).happen(village, random).isEmpty());
        assertEquals(0, elf.getHunger());
        assertTrue(new DirtEvent(0).happen(village, random).isEmpty());
        assertEquals(Cleanliness.GOOD, workshop.getCleanliness());
    }

    @Test
    @DisplayName("Les besoins augmentent la faim et la fatigue de chacun")
    void needs_increaseHungerAndFatigue() {
        new NeedsEvent(1).happen(village, random);
        assertTrue(elf.getHunger() > 0 && elf.getHunger() <= NeedsEvent.MAX_INCREASE);
        assertTrue(fairy.getFatigue() > 0);
    }

    @Test
    @DisplayName("Un personnage épuisé s'endort")
    void needs_exhaustedCharacter_fallsAsleep() {
        elf.increaseFatigue(95);
        List<String> events = new NeedsEvent(1).happen(village, random);
        assertTrue(elf.isResting());
        assertTrue(events.contains("Pippin is exhausted and falls asleep."));
    }

    @Test
    @DisplayName("La saleté dégrade la propreté jusqu'à « mauvais » et le signale")
    void dirt_degradesCleanliness() {
        DirtEvent dirt = new DirtEvent(1);
        dirt.happen(village, random);
        List<String> events = dirt.happen(village, random);
        assertEquals(Cleanliness.BAD, workshop.getCleanliness());
        assertTrue(events.contains("Workshop is now very dirty."));
    }

    @Test
    @DisplayName("Une aire de jeux se salit plus vite")
    void dirt_playgroundGetsDirtyFaster() throws VillageException {
        Playground playground = new Playground("Playground", 60, 10);
        village.addBuilding(playground);
        new DirtEvent(1).happen(village, random);
        assertEquals(Cleanliness.BAD, playground.getCleanliness());
    }

    @Test
    @DisplayName("Le réapprovisionnement remplit les réserves sans dépasser le maximum")
    void restock_fillsStorehouses() throws VillageException {
        Storehouse storehouse = new Storehouse("Storehouse");
        village.addBuilding(storehouse);
        RestockEvent restock = new RestockEvent(1);
        for (int i = 0; i < 20; i++) {
            restock.happen(village, random);
        }
        for (Food food : Food.values()) {
            assertEquals(Storehouse.MAX_PER_FOOD, storehouse.getQuantity(food));
        }
        assertTrue(restock.happen(village, random).isEmpty());
    }

    @Test
    @DisplayName("Les personnages éveillés font du bruit, pas ceux qui dorment")
    void sound_onlyAwakeCharacters() {
        fairy.rest();
        List<String> events = new SoundEvent(1).happen(village, random);
        assertEquals(1, events.size());
        assertTrue(elf.isNoisy());
        assertFalse(fairy.isNoisy());
    }

    @Test
    @DisplayName("Un lutin farceur fait une farce qui réjouit les humanoïdes")
    void prank_cheersUpHumanoids() {
        int before = fairy.getMagic();
        List<String> events = new PrankEvent(1).happen(village, random);
        assertTrue(elf.isPrankster());
        assertEquals(1, events.size());
        assertEquals(before + Elf.PRANK_HUMANOID_GAIN, fairy.getMagic());
    }
}
