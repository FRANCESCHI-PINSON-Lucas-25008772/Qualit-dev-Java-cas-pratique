package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.village.Santa;
import java.util.Objects;

/**
 * Santa asks for the maintenance of a dirty and empty building. Costs one action.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class MaintainCommand implements Command {

    private final Santa santa;
    private final Building building;

    /**
     * Creates the command.
     *
     * @param santa    Santa, not {@code null}
     * @param building the building to clean, not {@code null}
     */
    public MaintainCommand(Santa santa, Building building) {
        this.santa = Objects.requireNonNull(santa, "Santa is mandatory.");
        this.building = Objects.requireNonNull(building, "The building is mandatory.");
    }

    @Override
    public String execute() throws VillageException {
        santa.requestMaintenance(building);
        return building.getName() + " is clean again.";
    }

    @Override
    public String describe() {
        return "Maintain " + building.getName();
    }
}
