package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.model.village.Village;
import java.util.Objects;

/**
 * Shows the number of characters of the village and the characters of every building. Free.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class ShowVillageCommand implements Command {

    private final Village village;

    /**
     * Creates the command.
     *
     * @param village the village, not {@code null}
     */
    public ShowVillageCommand(Village village) {
        this.village = Objects.requireNonNull(village, "The village is mandatory.");
    }

    @Override
    public String execute() {
        return village.countCharacters() + " characters in the village, total magic " + village.countMagic()
                + ".\n" + village.showAllCharacters();
    }

    @Override
    public String describe() {
        return "Show the village";
    }
}
