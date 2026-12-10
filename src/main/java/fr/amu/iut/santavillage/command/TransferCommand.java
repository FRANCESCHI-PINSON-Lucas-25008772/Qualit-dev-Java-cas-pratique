package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Santa;
import java.util.Objects;

/**
 * Santa moves a character from one building to another. Costs one action.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class TransferCommand implements Command {

    private final Santa santa;
    private final Character character;
    private final Building from;
    private final Building to;

    /**
     * Creates the command.
     *
     * @param santa     Santa, not {@code null}
     * @param character the character to move, not {@code null}
     * @param from      the building where it is, not {@code null}
     * @param to        the destination, not {@code null}
     */
    public TransferCommand(Santa santa, Character character, Building from, Building to) {
        this.santa = Objects.requireNonNull(santa, "Santa is mandatory.");
        this.character = Objects.requireNonNull(character, "The character is mandatory.");
        this.from = Objects.requireNonNull(from, "The origin is mandatory.");
        this.to = Objects.requireNonNull(to, "The destination is mandatory.");
    }

    @Override
    public String execute() throws VillageException {
        santa.transfer(character, from, to);
        return character.getName() + " moved from " + from.getName() + " to " + to.getName() + ".";
    }

    @Override
    public String describe() {
        return "Transfer " + character.getName() + " to " + to.getName();
    }
}
