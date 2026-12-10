package fr.amu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.village.Santa;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.model.werewolf.Colony;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SimulationTest {

    private Village village;
    private Workshop workshop;
    private Elf elf;

    @BeforeEach
    void setUp() throws VillageException {
        village = new Village(1000, 100);
        workshop = new Workshop("Workshop", 50, 10);
        village.addBuilding(workshop);
        elf = new Elf("Pippin", Gender.MALE, 120);
        workshop.addCharacter(elf);
    }

    private Simulation simulation(int win, int lose) {
        return new Simulation(village, new Colony(), new Random(7), List.of(), win, lose);
    }

    @Test
    @DisplayName("Le seuil de défaite doit être sous le seuil de victoire")
    void thresholds_mustBeOrdered() {
        assertThrows(IllegalArgumentException.class, () -> simulation(10, 10));
    }

    @Test
    @DisplayName("Un tour fait travailler les personnages et avance l'horloge d'une heure")
    void nextTurn_runsActivitiesAndAdvancesClock() {
        Simulation simulation = simulation(1000, 0);
        TurnReport report = simulation.nextTurn();
        assertEquals(1, report.turn());
        assertEquals(Character.INITIAL_MAGIC + Character.ACTIVITY_MAGIC_GAIN, elf.getMagic());
        assertEquals(elf.getMagic(), report.magic());
        assertEquals(GameState.RUNNING, report.state());
        assertTrue(report.time().contains("09:00"));
    }

    @Test
    @DisplayName("Le Père Noël récupère ses actions à chaque tour")
    void nextTurn_givesSantaHisActionsBack() throws VillageException {
        Santa santa = village.getSanta();
        santa.beginTurn();
        workshop.getDirty();
        workshop.removeCharacter(elf);
        santa.requestMaintenance(workshop);
        simulation(1000, -1).nextTurn();
        assertEquals(Santa.ACTIONS_PER_TURN, santa.getRemainingActions());
    }

    @Test
    @DisplayName("Assez de magie : le Père Noël part en tournée, la partie est gagnée")
    void enoughMagic_won() {
        Simulation simulation = simulation(Character.INITIAL_MAGIC, 0);
        assertEquals(GameState.WON, simulation.nextTurn().state());
        assertThrows(IllegalStateException.class, simulation::nextTurn);
    }

    @Test
    @DisplayName("Trop peu de magie ou un village vide : la partie est perdue")
    void tooLittleMagicOrEmptyVillage_lost() {
        elf.decreaseMagic(Character.MAX_GAUGE);
        assertEquals(GameState.LOST, simulation(1000, 10).nextTurn().state());
    }

    @Test
    @DisplayName("Les événements par défaut sont tous appliqués sans erreur")
    void defaultEvents_runForManyTurns() {
        Simulation simulation = new Simulation(village, new Colony(), new Random(3), Simulation.defaultEvents(),
                100_000, -1);
        for (int i = 0; i < 50; i++) {
            simulation.nextTurn();
        }
        assertEquals(50, simulation.getTurn());
        assertEquals(GameState.RUNNING, simulation.getState());
    }
}
