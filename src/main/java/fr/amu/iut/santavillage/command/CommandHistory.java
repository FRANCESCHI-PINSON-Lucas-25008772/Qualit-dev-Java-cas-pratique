package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.exception.VillageException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Executes the commands and remembers the last ones that succeeded, the most recent first.
 * <p>
 * The history is kept in an {@link ArrayDeque} of limited size: a new command is pushed at the front and
 * the oldest one falls off the back. It is {@link Iterable}, with its own read-only iterator.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class CommandHistory implements Iterable<String> {

    /** Default number of commands remembered. */
    public static final int DEFAULT_SIZE = 20;

    private final Deque<String> done = new ArrayDeque<>();
    private final int maxSize;

    /** Creates a history of {@value #DEFAULT_SIZE} commands. */
    public CommandHistory() {
        this(DEFAULT_SIZE);
    }

    /**
     * Creates a history.
     *
     * @param maxSize the number of commands remembered, at least 1
     * @throws IllegalArgumentException if the size is not positive
     */
    public CommandHistory(int maxSize) {
        if (maxSize < 1) {
            throw new IllegalArgumentException("The history must keep at least one command.");
        }
        this.maxSize = maxSize;
    }

    /**
     * Executes a command and, if it succeeds, remembers it.
     *
     * @param command the command, not {@code null}
     * @return the result of the command
     * @throws VillageException if the command failed; it is then not remembered
     */
    public String execute(Command command) throws VillageException {
        String result = command.execute();
        done.addFirst(command.describe());
        if (done.size() > maxSize) {
            done.removeLast();
        }
        return result;
    }

    /**
     * Gives the number of commands remembered.
     *
     * @return the size of the history
     */
    public int size() {
        return done.size();
    }

    /**
     * Gives an iterator over the descriptions, the most recent first. It cannot remove anything.
     *
     * @return the iterator
     */
    @Override
    public Iterator<String> iterator() {
        Iterator<String> inner = done.iterator();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return inner.hasNext();
            }

            @Override
            public String next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return inner.next();
            }
        };
    }
}
