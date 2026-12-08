package fr.amu.iut.santavillage.view.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import fr.amu.iut.santavillage.factory.VillageFactory;
import fr.amu.iut.santavillage.simulation.Simulation;
import java.awt.GraphicsEnvironment;
import java.util.Random;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the window without showing it. Skipped on a machine without screen (the CI).
 */
class VillageWindowTest {

    @Test
    @DisplayName("La fenêtre affiche les bâtiments et les événements d'un tour")
    void window_showsBuildingsAndTurns() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "No screen: the graphical interface is not tested.");
        try (Simulation simulation = new VillageFactory(new Random(2)).createSimulation()) {
            VillageWindow[] window = new VillageWindow[1];
            SwingUtilities.invokeAndWait(() -> window[0] = new VillageWindow(simulation));
            SwingUtilities.invokeAndWait(() -> {
                assertTrue(window[0].getBuildingList().getModel().getSize() > 10);
                window[0].getBuildingList().setSelectedIndex(3);
                window[0].playTurn();
            });
            SwingUtilities.invokeAndWait(() -> {
                assertTrue(window[0].getLogText().contains("--- Turn 1"));
                assertTrue(window[0].getStatusText().startsWith("Turn 1"));
                window[0].dispose();
            });
        }
    }
}
