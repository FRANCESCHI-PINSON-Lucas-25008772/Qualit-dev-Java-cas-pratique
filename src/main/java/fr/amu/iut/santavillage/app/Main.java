package fr.amu.iut.santavillage.app;

/**
 * Console entry point of the Santa Village Simulator.
 * <p>
 * For now it only displays the welcome banner; it will delegate to the console
 * application once the view layer exists (roadmap step 1.9).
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
