package fr.amu.iut.santavillage.view.console;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Robust reading and writing on the console: wrong inputs are asked again, and the end of the input is
 * handled without error.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class ConsoleIO {

    private final Scanner scanner;
    private final PrintStream out;

    /**
     * Creates a console on the given streams.
     *
     * @param in  where the answers of the user are read, not {@code null}
     * @param out where the text is written, not {@code null}
     */
    public ConsoleIO(InputStream in, PrintStream out) {
        this.scanner = new Scanner(Objects.requireNonNull(in, "The input is mandatory."), StandardCharsets.UTF_8);
        this.out = Objects.requireNonNull(out, "The output is mandatory.");
    }

    /**
     * Writes a line.
     *
     * @param text the text
     */
    public void println(String text) {
        out.println(text);
    }

    /**
     * Asks for a whole number between two bounds, until the answer is valid.
     *
     * @param prompt the question
     * @param min    the smallest valid answer
     * @param max    the largest valid answer
     * @return the answer, or empty if the input is over
     */
    public Optional<Integer> readInt(String prompt, int min, int max) {
        while (true) {
            out.print(prompt + " [" + min + "-" + max + "] > ");
            out.flush();
            if (!scanner.hasNextLine()) {
                out.println();
                return Optional.empty();
            }
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return Optional.of(value);
                }
            } catch (NumberFormatException e) {
                // Not a number: asked again below.
            }
            out.println("Please type a number between " + min + " and " + max + ".");
        }
    }

    /**
     * Asks the user to choose one item of a list; 0 cancels.
     *
     * @param <T>   the type of the items
     * @param title the question
     * @param items the items, possibly empty
     * @param label how to display an item
     * @return the chosen item, or empty if cancelled, if the list is empty or if the input is over
     */
    public <T> Optional<T> choose(String title, List<? extends T> items, Function<? super T, String> label) {
        if (items.isEmpty()) {
            out.println("Nothing to choose.");
            return Optional.empty();
        }
        out.println(title);
        for (int i = 0; i < items.size(); i++) {
            out.printf("  %2d. %s%n", i + 1, label.apply(items.get(i)));
        }
        out.println("   0. Cancel");
        Optional<Integer> choice = readInt("Your choice", 0, items.size());
        if (choice.isEmpty() || choice.get() == 0) {
            return Optional.empty();
        }
        return Optional.of(items.get(choice.get() - 1));
    }
}
