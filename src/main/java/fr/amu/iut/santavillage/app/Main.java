package fr.amu.iut.santavillage.app;

import fr.amu.iut.santavillage.factory.VillageFactory;
import fr.amu.iut.santavillage.simulation.Simulation;
import fr.amu.iut.santavillage.view.console.ConsoleApp;
import fr.amu.iut.santavillage.view.console.ConsoleIO;
import java.util.Random;

/**
 * Console entry point of the Santa Village Simulator: shows the banner, creates the default village and
 * lets the user drive Santa.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Main {

    /** Title displayed in the welcome banner. */
    static final String TITLE = "Santa Village Simulator";

    private Main() {
        // Utility class: no instance.
    }

    /**
     * Starts the application.
     *
     * @param args command-line arguments, ignored
     */
    public static void main(String[] args) {
        System.out.println(banner());
        try (Simulation simulation = new VillageFactory(new Random()).createSimulation()) {
            new ConsoleApp(simulation, new ConsoleIO(System.in, System.out)).run();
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
