package fr.amu.iut.santavillage.model.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.ActionLimitReachedException;
import fr.amu.iut.santavillage.exception.CharacterNotAllowedException;
import fr.amu.iut.santavillage.exception.MaintenanceNotAllowedException;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Dormitory;
import fr.amu.iut.santavillage.model.building.Enclosure;
import fr.amu.iut.santavillage.model.building.ToyShop;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.common.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of Santa's actions.
 */
class SantaTest {

    private Santa santa;
    private Workshop workshop;
    private Dormitory dormitory;
    private Elf elf;

    @BeforeEach
    void setUp() throws VillageException {
        santa = Santa.getInstance();
        santa.beginTurn();
        workshop = new Workshop("Workshop", 80, 5);
        dormitory = new Dormitory("Chalet", 50, 5, Gender.MALE);
        elf = new Elf("Pipo", Gender.MALE, 120);
        workshop.addCharacter(elf);
    }

    @Test
    @DisplayName("Il n'y a qu'un seul Père Noël")
    void santa_isUnique() {
        assertSame(Santa.getInstance(), Santa.getInstance());
    }

    @Test
    @DisplayName("Examiner un bâtiment affiche ses caractéristiques et ses personnages, gratuitement")
    void examine_isFree() {
        String text = santa.examine(workshop);
        assertTrue(text.contains("Workshop"));
        assertTrue(text.contains("Pipo"));
        assertEquals(Santa.ACTIONS_PER_TURN, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Transférer un personnage le déplace et coûte une action")
    void transfer_movesCharacter() throws VillageException {
        santa.transfer(elf, workshop, dormitory);
        assertTrue(workshop.isEmpty());
        assertTrue(dormitory.getCharacters().contains(elf));
        assertEquals(Santa.ACTIONS_PER_TURN - 1, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Un transfert refusé ne change rien et ne coûte pas d'action")
    void refusedTransfer_changesNothing() {
        Enclosure enclosure = new Enclosure("Enclosure", 100, 5, true);
        assertThrows(CharacterNotAllowedException.class, () -> santa.transfer(elf, workshop, enclosure));
        assertTrue(workshop.getCharacters().contains(elf));
        assertTrue(enclosure.isEmpty());
        assertEquals(Santa.ACTIONS_PER_TURN, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Transférer depuis le mauvais bâtiment ou vers le même est une erreur")
    void transfer_wrongBuildings_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> santa.transfer(elf, dormitory, workshop));
        assertThrows(IllegalArgumentException.class, () -> santa.transfer(elf, workshop, workshop));
    }

    @Test
    @DisplayName("Demander l'entretien d'un bâtiment sale et vide le nettoie")
    void requestMaintenance_cleans() throws VillageException {
        ToyShop toyShop = new ToyShop("Toy shop", 40, 5);
        toyShop.getDirty();
        santa.requestMaintenance(toyShop);
        assertEquals(Cleanliness.GOOD, toyShop.getCleanliness());
        assertEquals(Santa.ACTIONS_PER_TURN - 1, santa.getRemainingActions());
        assertThrows(MaintenanceNotAllowedException.class, () -> santa.requestMaintenance(toyShop));
        assertEquals(Santa.ACTIONS_PER_TURN - 1, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Le nombre d'actions par tour est limité, et revient au tour suivant")
    void actions_areLimitedPerTurn() throws VillageException {
        ToyShop toyShop = new ToyShop("Toy shop", 40, 5);
        for (int action = 0; action < Santa.ACTIONS_PER_TURN; action++) {
            toyShop.getDirty();
            santa.requestMaintenance(toyShop);
        }
        toyShop.getDirty();
        assertThrows(ActionLimitReachedException.class, () -> santa.requestMaintenance(toyShop));
        assertThrows(ActionLimitReachedException.class, () -> santa.transfer(elf, workshop, dormitory));
        assertTrue(workshop.getCharacters().contains(elf));

        santa.beginTurn();
        assertEquals(Santa.ACTIONS_PER_TURN, santa.getRemainingActions());
    }
}
