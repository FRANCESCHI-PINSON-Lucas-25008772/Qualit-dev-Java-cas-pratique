package fr.amu.iut.santavillage.simulation;

/**
 * Is told what happens in the simulation.
 * <p>
 * Design: Observer. The simulation does not know who displays or records its turns: the console, the
 * graphical interface or the event log subscribe with {@link Simulation#addListener(SimulationListener)}.
 *
 * @author Kalvin Duran
 * @version 1.0
 */
@FunctionalInterface
public interface SimulationListener {

    /**
     * Called at the end of every turn.
     *
     * @param report what happened during the turn
     */
    void turnPlayed(TurnReport report);

    /**
     * Called once, when the game is won or lost. Does nothing by default.
     *
     * @param state the final state
     */
    default void gameOver(GameState state) {
        // Nothing by default.
    }
}
