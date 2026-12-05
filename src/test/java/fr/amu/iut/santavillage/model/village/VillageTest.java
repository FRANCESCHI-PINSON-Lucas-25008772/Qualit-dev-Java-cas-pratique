package fr.amu.iut.santavillage.model.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.UniqueBuildingException;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.exception.VillageLimitExceededException;
import fr.amu.iut.santavillage.model.building.ClockTower;
import fr.amu.iut.santavillage.model.building.SantaHouse;
import fr.amu.iut.santavillage.model.building.ToyShop;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.common.Gender;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the village.
 */
class VillageTest {

    private Village village;

    @BeforeEach
    void setUp() {
        village = new Village(500, 20);
    }

    @Test
    @DisplayName("Un nouveau village a le Père Noël, sa maison et la tour de l'horloge")
    void newVillage_hasSantaHouseAndClockTower() {
        assertSame(Santa.getInstance(), village.getSanta());
        assertEquals(2, village.getBuildings().size());
        assertTrue(village.getBuildings().get(0) instanceof SantaHouse);
        assertSame(village.getClockTower(), village.getBuildings().get(1));
        assertEquals(500, village.getMaxSurface());
        assertEquals(20, village.getMaxCapacity());
        assertEquals(SantaHouse.SURFACE + ClockTower.SURFACE, village.getUsedSurface());
    }

    @Test
    @DisplayName("Une superficie trop petite ou une capacité négative sont refusées")
    void invalidLimits_areRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Village(50, 20));
        assertThrows(IllegalArgumentException.class, () -> new Village(500, -1));
    }

    @Test
    @DisplayName("Une deuxième maison du Père Noël ou tour de l'horloge est refusée")
    void secondUniqueBuilding_isRejected() {
        assertThrows(UniqueBuildingException.class, () -> village.addBuilding(new SantaHouse()));
        assertThrows(UniqueBuildingException.class, () -> village.addBuilding(new ClockTower()));
    }

    @Test
    @DisplayName("La superficie et la capacité maximales du village sont respectées")
    void limits_areRespected() throws VillageException {
        village.addBuilding(new ToyShop("Toy shop", 100, 10));
        assertThrows(VillageLimitExceededException.class, () -> village.addBuilding(new ToyShop("Big", 300, 5)));
        assertThrows(VillageLimitExceededException.class, () -> village.addBuilding(new ToyShop("Crowded", 10, 11)));
        assertEquals(3, village.getBuildings().size());
        assertEquals(10, village.getTotalCapacity());
    }

    @Test
    @DisplayName("Le village compte et affiche ses personnages, et compte sa magie")
    void countsAndShowsCharacters() throws VillageException {
        assertEquals("Nobody in the village.\n", village.showAllCharacters());
        Workshop workshop = new Workshop("Workshop", 80, 5);
        ToyShop toyShop = new ToyShop("Toy shop", 40, 5);
        village.addBuilding(workshop);
        village.addBuilding(toyShop);
        Elf elf = new Elf("Pipo", Gender.MALE, 120);
        VisitingChild child = new VisitingChild("Lea", Gender.FEMALE, 8);
        workshop.addCharacter(elf);
        toyShop.addCharacter(child);

        assertEquals(2, village.countCharacters());
        assertEquals(2, village.getAllCharacters().size());
        String text = village.showAllCharacters();
        assertTrue(text.contains("Workshop:"));
        assertTrue(text.contains(elf.describe()));
        assertTrue(text.contains(child.describe()));
        assertEquals(50 + 2 * 50, village.countMagic());
        assertEquals(Optional.of(toyShop), village.findBuildingOf(child));
        assertEquals(Optional.empty(), village.findBuildingOf(new Elf("Ghost", Gender.MALE, 1)));
    }
}
