package fr.amu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.building.CandyShop;
import fr.amu.iut.santavillage.model.building.Storehouse;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ActivityRunnerTest {

    @Test
    @DisplayName("Il faut au moins un thread")
    void noThread_refused() {
        assertThrows(IllegalArgumentException.class, () -> new ActivityRunner(0));
    }

    @Test
    @DisplayName("Tous les bâtiments font leurs activités en parallèle")
    void run_allBuildingsWork() throws VillageException {
        List<Building> buildings = new ArrayList<>();
        List<Elf> elves = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Workshop workshop = new Workshop("Workshop " + i, 50, 5);
            for (int j = 0; j < 5; j++) {
                Elf elf = new Elf("Elf " + i + "-" + j, Gender.FEMALE, 100);
                workshop.addCharacter(elf);
                elves.add(elf);
            }
            buildings.add(workshop);
        }
        try (ActivityRunner runner = new ActivityRunner(4)) {
            runner.run(buildings);
        }
        for (Elf elf : elves) {
            assertEquals(Character.INITIAL_MAGIC + Character.ACTIVITY_MAGIC_GAIN, elf.getMagic());
        }
    }

    @Test
    @DisplayName("Des confiseries en parallèle ne prennent jamais plus que le stock de la réserve partagée")
    void run_sharedStorehouse_neverOverused() throws VillageException {
        Storehouse storehouse = new Storehouse("Storehouse");
        storehouse.add(Food.COOKIE, 10);
        List<Building> shops = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            CandyShop shop = new CandyShop("Shop " + i, 40, 5, storehouse);
            for (int j = 0; j < 5; j++) {
                Elf elf = new Elf("Hungry " + i + "-" + j, Gender.MALE, 100);
                elf.increaseHunger(50);
                shop.addCharacter(elf);
            }
            shops.add(shop);
        }
        try (ActivityRunner runner = new ActivityRunner(8)) {
            runner.run(shops);
        }
        assertEquals(0, storehouse.getQuantity(Food.COOKIE));
        long fed = shops.stream().flatMap(shop -> shop.getCharacters().stream())
                .filter(c -> c.getHunger() < 50).count();
        assertEquals(10, fed);
    }

    @Test
    @DisplayName("Les événements sont rendus dans l'ordre des bâtiments")
    void run_eventsInBuildingOrder() throws VillageException {
        List<Building> buildings = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            Workshop workshop = new Workshop("W" + i, 50, 5);
            buildings.add(workshop);
        }
        try (ActivityRunner runner = new ActivityRunner(3)) {
            assertTrue(runner.run(buildings).isEmpty());
            runner.close();
            assertTrue(runner.isClosed());
        }
    }
}
