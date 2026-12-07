package fr.amu.iut.santavillage.view.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.factory.VillageFactory;
import fr.amu.iut.santavillage.model.village.Santa;
import fr.amu.iut.santavillage.simulation.Simulation;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConsoleAppTest {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private ConsoleIO console(String input) {
        return new ConsoleIO(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    private String play(String input) {
        try (Simulation simulation = new VillageFactory(new Random(11)).createSimulation()) {
            simulation.getVillage().getSanta().beginTurn();
            new ConsoleApp(simulation, console(input)).run();
            return output.toString(StandardCharsets.UTF_8);
        }
    }

    @Test
    @DisplayName("Une saisie invalide est redemandée")
    void readInt_invalidAskedAgain() {
        assertEquals(Optional.of(3), console("abc\n12\n3\n").readInt("Number", 1, 5));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Please type a number between 1 and 5."));
    }

    @Test
    @DisplayName("La fin de l'entrée ou 0 annulent un choix")
    void choose_cancelOrEndOfInput() {
        assertEquals(Optional.empty(), console("0\n").choose("Pick", List.of("a"), s -> s));
        assertEquals(Optional.empty(), console("").choose("Pick", List.of("a"), s -> s));
        assertEquals(Optional.empty(), console("").choose("Pick", List.<String>of(), s -> s));
        assertEquals(Optional.of("b"), console("2\n").choose("Pick", List.of("a", "b"), s -> s));
    }

    @Test
    @DisplayName("Scénario : afficher le village, examiner, classer, finir le tour, quitter")
    void scenario_showExamineRankEndTurnQuit() {
        String text = play("1\n2\n1\n6\n9\n8\n0\n");
        assertTrue(text.contains("28 characters in the village"));
        assertTrue(text.contains("Santa's house (SantaHouse)"));
        assertTrue(text.contains(" 1. "));
        assertTrue(text.contains("=== Turn 1"));
        assertTrue(text.contains("--- Turn 1"));
        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    @DisplayName("Scénario : transférer un personnage coûte une action et apparaît dans l'historique")
    void scenario_transfer() {
        String text = play("4\n1\n1\n7\n0\n");
        assertTrue(text.contains("moved from"), text);
        assertTrue(text.contains(" - Transfer "));
        assertTrue(text.contains((Santa.ACTIONS_PER_TURN - 1) + " action(s) left"));
    }

    @Test
    @DisplayName("Scénario : entretenir un bâtiment propre est refusé proprement")
    void scenario_maintainRefused() {
        assertTrue(play("3\n1\n").contains("Impossible: Santa's house is already clean."));
    }
}
