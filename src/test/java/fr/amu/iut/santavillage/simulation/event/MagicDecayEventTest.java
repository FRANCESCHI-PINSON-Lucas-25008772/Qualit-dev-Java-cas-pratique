package fr.amu.iut.santavillage.simulation.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.village.Village;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MagicDecayEventTest {

    @Test
    @DisplayName("Chaque souci (faim, épuisement, bâtiment très sale) fait perdre de la magie")
    void decay_perTrouble() throws VillageException {
        Village village = new Village(1000, 100);
        Workshop workshop = new Workshop("Workshop", 50, 10);
        village.addBuilding(workshop);
        Elf happy = new Elf("Happy", Gender.MALE, 100);
        Elf unhappy = new Elf("Unhappy", Gender.FEMALE, 100);
        workshop.addCharacter(happy);
        workshop.addCharacter(unhappy);
        unhappy.increaseHunger(Character.MAX_GAUGE);
        unhappy.increaseFatigue(Character.MAX_GAUGE);
        MagicDecayEvent decay = new MagicDecayEvent(2);
        decay.happen(village, new Random(1));
        assertEquals(Character.INITIAL_MAGIC, happy.getMagic());
        assertEquals(Character.INITIAL_MAGIC - 4, unhappy.getMagic());
        workshop.getDirty();
        workshop.getDirty();
        decay.happen(village, new Random(1));
        assertEquals(Character.INITIAL_MAGIC - 2, happy.getMagic());
        assertEquals(Character.INITIAL_MAGIC - 10, unhappy.getMagic());
        assertThrows(IllegalArgumentException.class, () -> new MagicDecayEvent(-1));
    }
}
