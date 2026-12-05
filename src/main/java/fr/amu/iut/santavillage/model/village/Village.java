package fr.amu.iut.santavillage.model.village;

import fr.amu.iut.santavillage.exception.UniqueBuildingException;
import fr.amu.iut.santavillage.exception.VillageLimitExceededException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.building.ClockTower;
import fr.amu.iut.santavillage.model.building.SantaHouse;
import fr.amu.iut.santavillage.model.character.Character;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Santa's village: Santa, a maximum surface and capacity, and its buildings.
 * <p>
 * A new village already contains Santa's house and the clock tower, which are unique: adding another
 * one is refused.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Village {

    private final Santa santa;
    private final int maxSurface;
    private final int maxCapacity;
    private final List<Building> buildings;
    private final ClockTower clockTower;

    /**
     * Creates a village with Santa's house and the clock tower.
     *
     * @param maxSurface  the maximum total surface of the buildings, in square metres
     * @param maxCapacity the maximum total capacity of the buildings
     * @throws IllegalArgumentException if the surface is too small for Santa's house and the clock tower,
     *                                  or the capacity is negative
     */
    public Village(int maxSurface, int maxCapacity) {
        if (maxSurface < SantaHouse.SURFACE + ClockTower.SURFACE) {
            throw new IllegalArgumentException("The surface is too small for Santa's house and the clock tower.");
        }
        if (maxCapacity < 0) {
            throw new IllegalArgumentException("The capacity cannot be negative.");
        }
        this.santa = Santa.getInstance();
        this.maxSurface = maxSurface;
        this.maxCapacity = maxCapacity;
        this.buildings = new ArrayList<>();
        this.clockTower = new ClockTower();
        buildings.add(new SantaHouse());
        buildings.add(clockTower);
    }

    /**
     * Adds a building to the village.
     *
     * @param building the new building, not {@code null}
     * @throws UniqueBuildingException       if it is a second Santa's house or clock tower
     * @throws VillageLimitExceededException if the total surface or capacity would be too large
     */
    public void addBuilding(Building building) throws UniqueBuildingException, VillageLimitExceededException {
        Objects.requireNonNull(building, "The building is mandatory.");
        if (building instanceof SantaHouse || building instanceof ClockTower) {
            throw new UniqueBuildingException("There is only one " + building.getName() + " in the village.");
        }
        if (getUsedSurface() + building.getSurface() > maxSurface) {
            throw new VillageLimitExceededException("Not enough room in the village for " + building.getName() + ".");
        }
        if (getTotalCapacity() + building.getCapacity() > maxCapacity) {
            throw new VillageLimitExceededException("The village cannot host that many characters.");
        }
        buildings.add(building);
    }

    /**
     * Counts the characters present in the village.
     *
     * @return the number of characters in all the buildings
     */
    public int countCharacters() {
        int count = 0;
        for (Building building : buildings) {
            count += building.getNumberOfCharacters();
        }
        return count;
    }

    /**
     * Describes the characters of every building.
     *
     * @return one block per building that hosts characters
     */
    public String showAllCharacters() {
        StringBuilder text = new StringBuilder();
        for (Building building : buildings) {
            if (!building.isEmpty()) {
                text.append(building.getName()).append(':').append(building.showCharacters()).append('\n');
            }
        }
        return text.isEmpty() ? "Nobody in the village.\n" : text.toString();
    }

    /**
     * Gives all the characters of the village.
     *
     * @return a new list with the characters of every building
     */
    public List<Character> getAllCharacters() {
        List<Character> characters = new ArrayList<>();
        for (Building building : buildings) {
            characters.addAll(building.getCharacters());
        }
        return characters;
    }

    /**
     * Finds the building where a character is.
     *
     * @param character the character
     * @return its building, or empty if the character is not in the village
     */
    public Optional<Building> findBuildingOf(Character character) {
        for (Building building : buildings) {
            if (building.getCharacters().contains(character)) {
                return Optional.of(building);
            }
        }
        return Optional.empty();
    }

    /**
     * Counts the total Christmas magic of the village, with the clock tower.
     *
     * @return the total magic
     */
    public int countMagic() {
        return clockTower.countMagic(buildings);
    }

    /**
     * Gives the buildings, read-only.
     *
     * @return an unmodifiable view of the buildings
     */
    public List<Building> getBuildings() {
        return Collections.unmodifiableList(buildings);
    }

    /**
     * Gives Santa.
     *
     * @return Santa
     */
    public Santa getSanta() {
        return santa;
    }

    /**
     * Gives the clock tower.
     *
     * @return the clock tower of the village
     */
    public ClockTower getClockTower() {
        return clockTower;
    }

    /**
     * Gives the maximum surface.
     *
     * @return the maximum total surface, in square metres
     */
    public int getMaxSurface() {
        return maxSurface;
    }

    /**
     * Gives the maximum capacity.
     *
     * @return the maximum total capacity
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Gives the surface used by the buildings.
     *
     * @return the sum of the surfaces
     */
    public int getUsedSurface() {
        int total = 0;
        for (Building building : buildings) {
            total += building.getSurface();
        }
        return total;
    }

    /**
     * Gives the total capacity of the buildings.
     *
     * @return the sum of the capacities
     */
    public int getTotalCapacity() {
        int total = 0;
        for (Building building : buildings) {
            total += building.getCapacity();
        }
        return total;
    }
}
