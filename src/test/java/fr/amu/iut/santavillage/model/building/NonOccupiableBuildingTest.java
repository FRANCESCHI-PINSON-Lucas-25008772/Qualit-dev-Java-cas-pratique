package fr.amu.iut.santavillage.model.building;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.FoodOutOfStockException;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests of the buildings that cannot host characters: Santa's house, clock tower, storehouse.
 */
class NonOccupiableBuildingTest {

    @Test
    @DisplayName("La maison du Père Noël ne peut accueillir personne")
    void santaHouse_hostsNobody() {
        SantaHouse house = new SantaHouse();
        assertEquals(0, house.getCapacity());
        assertTrue(house.runActivities().isEmpty());
    }

    @Nested
    @DisplayName("Tour de l'horloge")
    class ClockTowerTest {

        @Test
        @DisplayName("Elle compte la magie totale du village, enfants comptés double")
        void countMagic_sumsEffectiveMagic() throws VillageException {
            ToyShop toyShop = new ToyShop("Toy shop", 40, 5);
            toyShop.addCharacter(new Elf("Pipo", Gender.MALE, 120));
            toyShop.addCharacter(new VisitingChild("Lea", Gender.FEMALE, 8));
            ClockTower tower = new ClockTower();

            int total = tower.countMagic(List.of(toyShop, tower));

            assertEquals(50 + 2 * 50, total);
            assertEquals(total, tower.getTotalMagic());
            assertTrue(tower.showBuilding().contains("total magic: 150"));
        }

        @Test
        @DisplayName("Elle donne l'heure simulée : 1er décembre 8h, puis une heure par tour")
        void time_startsDecemberFirstAndAdvances() {
            ClockTower tower = new ClockTower();
            assertEquals(ClockTower.START, tower.getTime());
            assertEquals("Tue 1 Dec, 08:00", tower.showTime());
            tower.advanceOneHour();
            assertEquals("Tue 1 Dec, 09:00", tower.showTime());
        }
    }

    @Nested
    @DisplayName("Réserve")
    class StorehouseTest {

        @Test
        @DisplayName("Les quantités sont limitées pour chaque nourriture")
        void add_isLimited() {
            Storehouse storehouse = new Storehouse("Storehouse");
            assertEquals(30, storehouse.add(Food.COOKIE, 30));
            assertEquals(Storehouse.MAX_PER_FOOD - 30, storehouse.add(Food.COOKIE, 30));
            assertEquals(Storehouse.MAX_PER_FOOD, storehouse.getQuantity(Food.COOKIE));
            assertEquals(0, storehouse.getQuantity(Food.CANDY));
            assertThrows(IllegalArgumentException.class, () -> storehouse.add(Food.CANDY, -1));
        }

        @Test
        @DisplayName("Prendre une nourriture absente lève une exception")
        void take_whenEmpty_isRejected() throws FoodOutOfStockException {
            Storehouse storehouse = new Storehouse("Storehouse");
            assertEquals(Optional.empty(), storehouse.findAvailableFood());
            storehouse.add(Food.OATMEAL, 1);
            assertEquals(Optional.of(Food.OATMEAL), storehouse.findAvailableFood());
            storehouse.take(Food.OATMEAL);
            assertThrows(FoodOutOfStockException.class, () -> storehouse.take(Food.OATMEAL));
        }

        @Test
        @DisplayName("Une réserve ne nécessite jamais d'entretien")
        void storehouse_neverDirty() {
            Storehouse storehouse = new Storehouse("Storehouse");
            storehouse.getDirty();
            assertEquals(Cleanliness.GOOD, storehouse.getCleanliness());
            assertFalse(storehouse.needsMaintenance());
            assertTrue(storehouse.showBuilding().contains("stock:"));
        }
    }

    @Test
    @DisplayName("Propreté : se salir et besoin d'entretien")
    void cleanliness_degradeAndDirty() {
        assertEquals(Cleanliness.CORRECT, Cleanliness.GOOD.degrade());
        assertEquals(Cleanliness.BAD, Cleanliness.CORRECT.degrade());
        assertEquals(Cleanliness.BAD, Cleanliness.BAD.degrade());
        assertFalse(Cleanliness.GOOD.isDirty());
        assertTrue(Cleanliness.CORRECT.isDirty());
    }
}
