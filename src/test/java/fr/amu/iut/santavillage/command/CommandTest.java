package fr.amu.iut.santavillage.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.ActionLimitReachedException;
import fr.amu.iut.santavillage.exception.CharacterNotAllowedException;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Enclosure;
import fr.amu.iut.santavillage.model.building.ToyShop;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.Reindeer;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.village.Santa;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.model.werewolf.Colony;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommandTest {

    private Village village;
    private Santa santa;
    private Workshop workshop;
    private ToyShop toyShop;
    private Elf elf;
    private Reindeer reindeer;
    private CommandHistory history;

    @BeforeEach
    void setUp() throws VillageException {
        village = new Village(1000, 100);
        santa = village.getSanta();
        santa.beginTurn();
        workshop = new Workshop("Workshop", 50, 10);
        toyShop = new ToyShop("Toy shop", 40, 10);
        Enclosure stable = new Enclosure("Stable", 80, 5, true);
        village.addBuilding(workshop);
        village.addBuilding(toyShop);
        village.addBuilding(stable);
        elf = new Elf("Pippin", Gender.MALE, 120);
        reindeer = new Reindeer("Rudolph", Gender.MALE, 8);
        workshop.addCharacter(elf);
        stable.addCharacter(reindeer);
        history = new CommandHistory(2);
    }

    @Test
    @DisplayName("Examiner un bâtiment est gratuit")
    void examine_free() throws VillageException {
        String result = history.execute(new ExamineCommand(santa, workshop));
        assertTrue(result.contains("Pippin"));
        assertEquals(Santa.ACTIONS_PER_TURN, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Transférer coûte une action et déplace le personnage")
    void transfer_movesAndCostsAction() throws VillageException {
        history.execute(new TransferCommand(santa, elf, workshop, toyShop));
        assertTrue(toyShop.getCharacters().contains(elf));
        assertEquals(Santa.ACTIONS_PER_TURN - 1, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Un transfert refusé n'est pas gardé dans l'historique")
    void transfer_refused_notRemembered() {
        Enclosure stable = (Enclosure) village.findBuildingOf(reindeer).orElseThrow();
        assertThrows(CharacterNotAllowedException.class,
                () -> history.execute(new TransferCommand(santa, reindeer, stable, toyShop)));
        assertEquals(0, history.size());
    }

    @Test
    @DisplayName("Entretenir nettoie un bâtiment sale et vide ; sans action restante c'est refusé")
    void maintain_cleansThenLimit() throws VillageException {
        toyShop.getDirty();
        history.execute(new MaintainCommand(santa, toyShop));
        assertEquals(Cleanliness.GOOD, toyShop.getCleanliness());
        while (santa.getRemainingActions() > 0) {
            toyShop.getDirty();
            history.execute(new MaintainCommand(santa, toyShop));
        }
        toyShop.getDirty();
        assertThrows(ActionLimitReachedException.class, () -> new MaintainCommand(santa, toyShop).execute());
    }

    @Test
    @DisplayName("Les affichages du village, de la colonie et du classement fonctionnent")
    void displays() throws VillageException {
        elf.increaseMagic(10);
        assertTrue(history.execute(new ShowVillageCommand(village)).startsWith("2 characters"));
        assertEquals("No pack in the village.\n", new ShowColonyCommand(new Colony()).execute());
        List<String> lines = new RankingCommand(village).execute().lines().toList();
        assertTrue(lines.get(0).contains("Pippin"));
        assertTrue(lines.get(1).contains("Rudolph"));
    }

    @Test
    @DisplayName("L'historique garde les dernières commandes, la plus récente d'abord")
    void history_keepsLastCommands() throws VillageException {
        history.execute(new ExamineCommand(santa, workshop));
        history.execute(new ShowVillageCommand(village));
        history.execute(new RankingCommand(village));
        Iterator<String> iterator = history.iterator();
        assertEquals("Rank the characters by magic", iterator.next());
        assertEquals("Show the village", iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
        assertThrows(IllegalArgumentException.class, () -> new CommandHistory(0));
    }
}
