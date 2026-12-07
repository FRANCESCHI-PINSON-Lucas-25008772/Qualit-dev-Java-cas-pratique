package fr.amu.iut.santavillage.simulation;

import java.util.List;

/**
 * What happened during one turn of the simulation.
 *
 * @param turn   the number of the turn, from 1
 * @param time   the time given by the clock tower at the end of the turn
 * @param magic  the total Christmas magic of the village at the end of the turn
 * @param events what happened, in order
 * @param state  the state of the game after the turn
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public record TurnReport(int turn, String time, int magic, List<String> events, GameState state) {

    /**
     * Creates a report; the list of events is copied and cannot be modified.
     *
     * @param turn   the number of the turn
     * @param time   the time of the clock tower
     * @param magic  the total magic
     * @param events what happened
     * @param state  the state of the game
     */
    public TurnReport {
        events = List.copyOf(events);
    }
}
