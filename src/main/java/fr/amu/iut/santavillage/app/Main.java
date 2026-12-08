package fr.amu.iut.santavillage.app;

import fr.amu.iut.santavillage.factory.VillageFactory;
import fr.amu.iut.santavillage.simulation.Difficulty;
import fr.amu.iut.santavillage.simulation.Simulation;
import fr.amu.iut.santavillage.view.console.ConsoleApp;
import fr.amu.iut.santavillage.view.console.ConsoleIO;
import fr.amu.iut.santavillage.view.gui.GuiLauncher;
import java.util.List;
import java.util.Random;

/**
 * Console entry point of the Santa Village Simulator: shows the banner, asks for the difficulty, creates
 * the default village and lets the user drive Santa. With {@code --gui}, opens the Swing interface instead.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Main {

    /** Title displayed in the welcome banner. */
    static final String TITLE = "Santa Village Simulator";
    /** Command-line option opening the graphical interface. */
    static final String GUI_OPTION = "--gui";

    private Main() {
        // Utility class: no instance.
    }

    /**
     * Starts the application.
     *
     * @param args command-line arguments: {@code --gui} opens the graphical interface instead of the console
     */
    public static void main(String[] args) {
        if (List.of(args).contains(GUI_OPTION)) {
            GuiLauncher.launch();
            return;
        }
        System.out.println(banner());
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        Difficulty difficulty = io.choose("Choose the difficulty:", List.of(Difficulty.values()), Difficulty::name)
                .orElse(Difficulty.NORMAL);
        try (Simulation simulation = new VillageFactory(new Random()).createSimulation(difficulty)) {
            new ConsoleApp(simulation, io).run();
        }
    }

    /**
     * Builds the welcome banner shown at startup.
     *
     * @return the banner text, never {@code null}
     */
    static String banner() {
        String line = "*".repeat(TITLE.length() + 4);
        return line + System.lineSeparator()
                + "* " + TITLE + " *" + System.lineSeparator()
                + line;
    }
}
