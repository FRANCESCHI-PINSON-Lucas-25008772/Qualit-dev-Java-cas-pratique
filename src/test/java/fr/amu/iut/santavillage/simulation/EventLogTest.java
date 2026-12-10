package fr.amu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.model.werewolf.Colony;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EventLogTest {

    @Test
    @DisplayName("Le journal garde les dernières lignes, la plus ancienne d'abord")
    void log_keepsLastLines() {
        EventLog log = new EventLog(3);
        log.turnPlayed(new TurnReport(1, "08:00", 10, List.of("a", "b"), GameState.RUNNING));
        log.gameOver(GameState.WON);
        Iterator<String> iterator = log.iterator();
        assertEquals("a", iterator.next());
        assertEquals("b", iterator.next());
        assertEquals(GameState.WON.getMessage(), iterator.next());
        assertEquals(3, log.size());
        assertThrows(UnsupportedOperationException.class, iterator::remove);
        assertThrows(IllegalArgumentException.class, () -> new EventLog(0));
    }

    @Test
    @DisplayName("Les observateurs sont prévenus de chaque tour et de la fin de partie")
    void listeners_notified() {
        Village village = new Village(1000, 100);
        List<String> seen = new ArrayList<>();
        SimulationListener listener = new SimulationListener() {
            @Override
            public void turnPlayed(TurnReport report) {
                seen.add("turn " + report.turn());
            }

            @Override
            public void gameOver(GameState state) {
                seen.add(state.name());
            }
        };
        try (Simulation simulation = new Simulation(village, new Colony(), new Random(1), List.of(),
                Character.MAX_GAUGE, -1)) {
            simulation.addListener(listener);
            simulation.addListener(new EventLog());
            simulation.nextTurn();
            simulation.removeListener(listener);
        }
        assertEquals(List.of("turn 1", "LOST"), seen);
    }
}
