package fr.amu.iut.santavillage.view.gui;

import fr.amu.iut.santavillage.factory.VillageFactory;
import fr.amu.iut.santavillage.simulation.Difficulty;
import fr.amu.iut.santavillage.simulation.Simulation;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Random;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Starts the graphical interface: asks for the difficulty, then opens the window of the village.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class GuiLauncher {

    private GuiLauncher() {
        // Utility class: no instance.
    }

    /** Opens the window, on the Swing thread. */
    public static void launch() {
        SwingUtilities.invokeLater(GuiLauncher::open);
    }

    private static void open() {
        Difficulty difficulty = (Difficulty) JOptionPane.showInputDialog(null, "Choose the difficulty:",
                "Santa Village Simulator", JOptionPane.QUESTION_MESSAGE, null, Difficulty.values(),
                Difficulty.NORMAL);
        if (difficulty == null) {
            return;
        }
        Simulation simulation = new VillageFactory(new Random()).createSimulation(difficulty);
        VillageWindow window = new VillageWindow(simulation);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                simulation.close();
            }
        });
        window.setVisible(true);
    }
}
