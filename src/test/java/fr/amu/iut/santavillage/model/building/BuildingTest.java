package fr.amu.iut.santavillage.model.building;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.BuildingFullException;
import fr.amu.iut.santavillage.exception.CharacterNotAllowedException;
import fr.amu.iut.santavillage.exception.MaintenanceNotAllowedException;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.Reindeer;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.common.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests of the behaviour shared by all buildings, through a {@link ToyShop} of capacity 2.
 */
class BuildingTest {

    private ToyShop toyShop;
    private Elf elf;

    @BeforeEach
    void setUp() {
        toyShop = new ToyShop("Toy shop", 40, 2);
        elf = new Elf("Pipo", Gender.MALE, 120);
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("Un nouveau bâtiment est propre, vide, avec ses caractéristiques")
        void newBuilding_isCleanAndEmpty() {
            assertEquals("Toy shop", toyShop.getName());
            assertEquals(40, toyShop.getSurface());
            assertEquals(2, toyShop.getCapacity());
            assertFalse(toyShop.isOutdoor());
            assertEquals(Cleanliness.GOOD, toyShop.getCleanliness());
            assertTrue(toyShop.isEmpty());
            assertEquals(0, toyShop.getNumberOfCharacters());
        }

        @Test
        @DisplayName("Nom vide, superficie nulle ou capacité négative sont refusés")
        void invalidValues_areRejected() {
            assertThrows(IllegalArgumentException.class, () -> new ToyShop(" ", 40, 2));
            assertThrows(NullPointerException.class, () -> new ToyShop(null, 40, 2));
            assertThrows(IllegalArgumentException.class, () -> new ToyShop("Shop", 0, 2));
            assertThrows(IllegalArgumentException.class, () -> new ToyShop("Shop", 40, -1));
        }
    }

    @Nested
    @DisplayName("Accueillir et faire sortir")
    class Welcome {

        @Test
        @DisplayName("Un personnage accepté entre puis sort")
        void addThenRemove() throws VillageException {
            toyShop.addCharacter(elf);
            assertEquals(1, toyShop.getNumberOfCharacters());
            assertTrue(toyShop.getCharacters().contains(elf));
            toyShop.removeCharacter(elf);
            assertTrue(toyShop.isEmpty());
        }

        @Test
        @DisplayName("Un bâtiment plein refuse un nouveau personnage")
        void fullBuilding_isRejected() throws VillageException {
            toyShop.addCharacter(elf);
            toyShop.addCharacter(new Elf("Pepin", Gender.MALE, 100));
            assertTrue(toyShop.isFull());
            assertThrows(BuildingFullException.class, () -> toyShop.addCharacter(new Elf("Zip", Gender.MALE, 50)));
        }

        @Test
        @DisplayName("Un personnage non autorisé est refusé")
        void notAllowed_isRejected() {
            Character reindeer = new Reindeer("Rudolph", Gender.MALE, 8);
            assertThrows(CharacterNotAllowedException.class, () -> toyShop.addCharacter(reindeer));
        }

        @Test
        @DisplayName("Un personnage déjà présent ou absent est une erreur de programmation")
        void duplicateOrAbsent_isRejected() throws VillageException {
            toyShop.addCharacter(elf);
            assertThrows(IllegalArgumentException.class, () -> toyShop.addCharacter(elf));
            toyShop.removeCharacter(elf);
            assertThrows(IllegalArgumentException.class, () -> toyShop.removeCharacter(elf));
        }

        @Test
        @DisplayName("La liste des occupants ne peut pas être modifiée de l'extérieur")
        void characters_areReadOnly() {
            assertThrows(UnsupportedOperationException.class, () -> toyShop.getCharacters().add(elf));
        }
    }

    @Nested
    @DisplayName("Propreté et entretien")
    class Maintenance {

        @Test
        @DisplayName("Un bâtiment se salit : bon, correct, mauvais, mauvais")
        void getDirty_degradesStepByStep() {
            toyShop.getDirty();
            assertEquals(Cleanliness.CORRECT, toyShop.getCleanliness());
            toyShop.getDirty();
            toyShop.getDirty();
            assertEquals(Cleanliness.BAD, toyShop.getCleanliness());
        }

        @Test
        @DisplayName("Un bâtiment sale et vide peut être entretenu")
        void dirtyAndEmpty_canBeMaintained() throws VillageException {
            toyShop.getDirty();
            assertTrue(toyShop.needsMaintenance());
            toyShop.maintain();
            assertEquals(Cleanliness.GOOD, toyShop.getCleanliness());
        }

        @Test
        @DisplayName("Un bâtiment propre ou occupé ne peut pas être entretenu")
        void cleanOrOccupied_cannotBeMaintained() throws VillageException {
            assertThrows(MaintenanceNotAllowedException.class, () -> toyShop.maintain());
            toyShop.getDirty();
            toyShop.addCharacter(elf);
            assertThrows(MaintenanceNotAllowedException.class, () -> toyShop.maintain());
        }
    }

    @Nested
    @DisplayName("Affichage")
    class Display {

        @Test
        @DisplayName("L'affichage contient les caractéristiques du bâtiment et de ses personnages")
        void showBuilding_containsBuildingAndCharacters() throws VillageException {
            assertTrue(toyShop.showBuilding().contains("(empty)"));
            toyShop.addCharacter(elf);
            String text = toyShop.showBuilding();
            assertTrue(text.contains("Toy shop (ToyShop)"));
            assertTrue(text.contains("surface: 40"));
            assertTrue(text.contains("capacity: 2"));
            assertTrue(text.contains("cleanliness: GOOD"));
            assertTrue(text.contains("characters inside: 1"));
            assertTrue(text.contains(elf.describe()));
        }
    }

    @Test
    @DisplayName("Les enfants visiteurs se divertissent partout où ils sont")
    void visitingChild_hasFunEverywhere() throws VillageException {
        VisitingChild child = new VisitingChild("Lea", Gender.FEMALE, 8);
        CandyShop candyShop = new CandyShop("Candy shop", 40, 5, new Storehouse("Storehouse"));
        candyShop.addCharacter(child);
        candyShop.runActivities();
        assertEquals(Character.INITIAL_MAGIC + Character.ACTIVITY_MAGIC_GAIN, child.getMagic());
    }
}
