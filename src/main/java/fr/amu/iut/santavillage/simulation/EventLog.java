package fr.amu.iut.santavillage.simulation;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;

/**
 * Keeps the last events of the simulation, the oldest first, to show them again later.
 * <p>
 * The events are kept in a {@link LinkedList}, which adds at the end and removes at the start in constant
 * time. The log listens to the simulation and is safe to read from another thread (the graphical
 * interface).
 *
 * @author Kalvin Duran
 * @version 1.0
 */
public final class EventLog implements SimulationListener, Iterable<String> {

    /** Default number of events kept. */
    public static final int DEFAULT_SIZE = 200;

    private final LinkedList<String> lines = new LinkedList<>();
    private final int maxSize;

    /** Creates a log of {@value #DEFAULT_SIZE} events. */
    public EventLog() {
        this(DEFAULT_SIZE);
    }

    /**
     * Creates a log.
     *
     * @param maxSize the number of events kept, at least 1
     * @throws IllegalArgumentException if the size is not positive
     */
    public EventLog(int maxSize) {
        if (maxSize < 1) {
            throw new IllegalArgumentException("The log must keep at least one event.");
        }
        this.maxSize = maxSize;
    }

    @Override
    public synchronized void turnPlayed(TurnReport report) {
        add("--- Turn " + report.turn() + " (" + report.time() + "), magic " + report.magic() + " ---");
        for (String event : report.events()) {
            add(event);
        }
    }

    @Override
    public synchronized void gameOver(GameState state) {
        add(state.getMessage());
    }

    private void add(String line) {
        lines.addLast(line);
        if (lines.size() > maxSize) {
            lines.removeFirst();
        }
    }

    /**
     * Gives the number of lines kept.
     *
     * @return the size of the log
     */
    public synchronized int size() {
        return lines.size();
    }

    /**
     * Gives an iterator over a snapshot of the log, the oldest line first.
     *
     * @return a read-only iterator
     */
    @Override
    public synchronized Iterator<String> iterator() {
        return Collections.unmodifiableList(new LinkedList<>(lines)).iterator();
    }
}
