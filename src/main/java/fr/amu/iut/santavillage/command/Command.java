package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.exception.VillageException;

/**
 * An action the user asks Santa to do.
 * <p>
 * Design: Command. Each request is an object, built by the interface (console or graphical) and executed
 * the same way, then kept in the {@link CommandHistory}. The interfaces never call the model directly.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public interface Command {

    /**
     * Executes the action.
     *
     * @return the result, for display
     * @throws VillageException if the action is not possible (no action left, building full, ...)
     */
    String execute() throws VillageException;

    /**
     * Describes the action, for the history.
     *
     * @return a short description
     */
    String describe();
}
