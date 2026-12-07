package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.village.Santa;
import java.util.Objects;

/**
 * Santa examines a building: its characteristics and its characters. This action is free.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class ExamineCommand implements Command {

    private final Santa santa;
    private final Building building;

    /**
     * Creates the command.
     *
     * @param santa    Santa, not {@code null}
     * @param building the building to examine, not {@code null}
     */
    public ExamineCommand(Santa santa, Building building) {
        this.santa = Objects.requireNonNull(santa, "Santa is mandatory.");
        this.building = Objects.requireNonNull(building, "The building is mandatory.");
    }

    @Override
    public String execute() {
        return santa.examine(building);
    }

    @Override
    public String describe() {
        return "Examine " + building.getName();
    }
}
