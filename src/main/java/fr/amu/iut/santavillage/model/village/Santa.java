package fr.amu.iut.santavillage.model.village;

import fr.amu.iut.santavillage.exception.ActionLimitReachedException;
import fr.amu.iut.santavillage.exception.BuildingFullException;
import fr.amu.iut.santavillage.exception.CharacterNotAllowedException;
import fr.amu.iut.santavillage.exception.MaintenanceNotAllowedException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import java.util.Objects;

/**
 * Santa Claus, driven by the user. He has no characteristic, but a limited number of actions per turn.
 * <p>
 * Design: Singleton. There is only one Santa: the constructor is private and the only instance is
 * given by {@link #getInstance()}. The instance is created when the class is loaded, which is
 * thread-safe without any lock.
 * <p>
 * Examining a building is free; maintaining and transferring cost one action each, only when they
 * succeed.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Santa {

    /** Number of actions Santa can do at each turn. */
    public static final int ACTIONS_PER_TURN = 3;

    private static final Santa INSTANCE = new Santa();

    private int remainingActions;

    private Santa() {
        remainingActions = ACTIONS_PER_TURN;
    }

    /**
     * Gives the one and only Santa.
     *
     * @return Santa
     */
    public static Santa getInstance() {
        return INSTANCE;
    }

    /** Starts a new turn: Santa gets all his actions back. */
    public void beginTurn() {
        remainingActions = ACTIONS_PER_TURN;
    }

    /**
     * Gives the number of actions left for this turn.
     *
     * @return the remaining actions
     */
    public int getRemainingActions() {
        return remainingActions;
    }

    /**
     * Examines a building: its characteristics and its characters. This action is free.
     *
     * @param building the building, not {@code null}
     * @return the description of the building
     */
    public String examine(Building building) {
        return building.showBuilding();
    }

    /**
     * Asks for the maintenance of a building.
     *
     * @param building the building to clean, not {@code null}
     * @throws ActionLimitReachedException    if Santa has no action left
     * @throws MaintenanceNotAllowedException if the building is clean or not empty
     */
    public void requestMaintenance(Building building)
            throws ActionLimitReachedException, MaintenanceNotAllowedException {
        checkActionLeft();
        building.maintain();
        remainingActions--;
    }

    /**
     * Moves a character from one building to another. If the move is refused, nothing changes.
     *
     * @param character the character to move, not {@code null}
     * @param from      the building where the character is, not {@code null}
     * @param to        the destination, not {@code null}
     * @throws ActionLimitReachedException  if Santa has no action left
     * @throws CharacterNotAllowedException if the character is not allowed in the destination
     * @throws BuildingFullException        if the destination is full
     * @throws IllegalArgumentException     if the character is not in {@code from}, or both buildings are
     *                                      the same
     */
    public void transfer(Character character, Building from, Building to)
            throws ActionLimitReachedException, CharacterNotAllowedException, BuildingFullException {
        Objects.requireNonNull(character, "The character is mandatory.");
        if (from == to) {
            throw new IllegalArgumentException("The two buildings must be different.");
        }
        if (!from.getCharacters().contains(character)) {
            throw new IllegalArgumentException(character.getName() + " is not in " + from.getName() + ".");
        }
        checkActionLeft();
        to.addCharacter(character);
        from.removeCharacter(character);
        remainingActions--;
    }

    private void checkActionLeft() throws ActionLimitReachedException {
        if (remainingActions == 0) {
            throw new ActionLimitReachedException("Santa has no action left for this turn.");
        }
    }
}
