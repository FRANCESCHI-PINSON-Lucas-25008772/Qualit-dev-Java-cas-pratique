package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.model.werewolf.Colony;
import java.util.Objects;

/**
 * Shows the werewolves of every pack of the colony. Free.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class ShowColonyCommand implements Command {

    private final Colony colony;

    /**
     * Creates the command.
     *
     * @param colony the colony, not {@code null}
     */
    public ShowColonyCommand(Colony colony) {
        this.colony = Objects.requireNonNull(colony, "The colony is mandatory.");
    }

    @Override
    public String execute() {
        return colony.showAllWerewolves();
    }

    @Override
    public String describe() {
        return "Show the werewolf colony";
    }
}
