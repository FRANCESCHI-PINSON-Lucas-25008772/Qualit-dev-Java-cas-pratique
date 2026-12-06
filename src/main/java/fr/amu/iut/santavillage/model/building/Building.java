package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.exception.BuildingFullException;
import fr.amu.iut.santavillage.exception.CharacterNotAllowedException;
import fr.amu.iut.santavillage.exception.MaintenanceNotAllowedException;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Humanoid;
import fr.amu.iut.santavillage.model.character.LivingSnowman;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Cleanliness;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Building of Santa's village, which may host characters.
 * <p>
 * Each kind of building decides who it accepts ({@link #accepts(Character)}) and what its occupants
 * do automatically at each turn ({@link #applyActivity(Character)}).
 * <p>
 * Design: {@link #runActivities()} is a Template Method. The common part (visiting children have fun
 * everywhere, living snowmen melt indoors) is written once here; each subclass only gives its own
 * activity.
 *
 * @author Ombeline Chaud, Mathis Lauriol-Torcq
 * @version 1.0
 */
public abstract class Building {

    /** Fatigue recovered at each turn by a character resting in a building made for that. */
    public static final int REST_RECOVERY = 15;

    private final String name;
    private final int surface;
    private final int capacity;
    private final boolean outdoor;
    private Cleanliness cleanliness;
    private final List<Character> characters;

    /**
     * Creates a clean and empty building.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     * @param outdoor  {@code true} for an open-air place
     * @throws IllegalArgumentException if the name is blank, the surface not positive or the capacity
     *                                  negative
     */
    protected Building(String name, int surface, int capacity, boolean outdoor) {
        Objects.requireNonNull(name, "The name is mandatory.");
        if (name.isBlank()) {
            throw new IllegalArgumentException("The name cannot be blank.");
        }
        if (surface <= 0) {
            throw new IllegalArgumentException("The surface must be positive.");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("The capacity cannot be negative.");
        }
        this.name = name;
        this.surface = surface;
        this.capacity = capacity;
        this.outdoor = outdoor;
        this.cleanliness = Cleanliness.GOOD;
        this.characters = new ArrayList<>();
    }

    /**
     * Tells whether this kind of building accepts this kind of character (room left is not checked).
     *
     * @param character the character, not {@code null}
     * @return {@code true} if the character is allowed in
     */
    public abstract boolean accepts(Character character);

    /**
     * Makes one occupant do the activity of this building (work, rest, eat...).
     *
     * @param character an occupant of the building
     */
    protected abstract void applyActivity(Character character);

    /**
     * Welcomes a character in the building.
     *
     * @param character the character entering, not {@code null}
     * @throws CharacterNotAllowedException if this kind of character is not allowed here
     * @throws BuildingFullException        if there is no room left
     * @throws IllegalArgumentException     if the character is already in the building
     */
    public void addCharacter(Character character) throws CharacterNotAllowedException, BuildingFullException {
        Objects.requireNonNull(character, "The character is mandatory.");
        if (characters.contains(character)) {
            throw new IllegalArgumentException(character.getName() + " is already in " + name + ".");
        }
        if (!accepts(character)) {
            throw new CharacterNotAllowedException(character.getName() + " is not allowed in " + name + ".");
        }
        if (isFull()) {
            throw new BuildingFullException(name + " is full.");
        }
        characters.add(character);
    }

    /**
     * Makes a character leave the building.
     *
     * @param character the character leaving
     * @throws IllegalArgumentException if the character is not in the building
     */
    public void removeCharacter(Character character) {
        if (!characters.remove(character)) {
            throw new IllegalArgumentException("This character is not in " + name + ".");
        }
    }

    /**
     * Makes every occupant do the activity of the building, for one turn.
     * <p>
     * Visiting children have fun wherever they are, except in a resting place where they rest.
     * A living snowman in a closed building gets closer to melting; a melted snowman is removed
     * (with {@link Iterator#remove()}, the safe way to remove while iterating).
     *
     * @return what happened worth telling the user (melted snowmen), possibly empty
     */
    public final List<String> runActivities() {
        List<String> events = new ArrayList<>();
        Iterator<Character> iterator = characters.iterator();
        while (iterator.hasNext()) {
            Character character = iterator.next();
            if (character instanceof VisitingChild child && !isRestingPlace()) {
                child.haveFun();
            } else {
                applyActivity(character);
            }
            if (character instanceof LivingSnowman snowman && hasMelted(snowman)) {
                iterator.remove();
                events.add(snowman.getName() + " melted in " + name + ".");
            }
        }
        return events;
    }

    /**
     * Tells whether the building is a place to rest (where children rest instead of having fun).
     *
     * @return {@code false} by default
     */
    protected boolean isRestingPlace() {
        return false;
    }

    /**
     * Makes a character rest here for one turn.
     *
     * @param character the resting character
     */
    protected static void restHere(Character character) {
        character.rest();
        character.recover(REST_RECOVERY);
    }

    /**
     * Tells whether a character may go where humanoids go: a humanoid, or a solitary werewolf in human
     * form (the "condition" of the subject).
     *
     * @param character the character
     * @return {@code true} if it counts as a humanoid for the admission
     */
    protected static boolean isHumanLike(Character character) {
        return character instanceof Humanoid || character instanceof Werewolf werewolf && werewolf.canPassAsHuman();
    }

    /**
     * Tells whether the building needs maintenance.
     *
     * @return {@code true} if it is not perfectly clean
     */
    public boolean needsMaintenance() {
        return cleanliness.isDirty();
    }

    /**
     * Cleans the building, which is only possible when it is dirty and empty.
     *
     * @throws MaintenanceNotAllowedException if the building is already clean or not empty
     */
    public void maintain() throws MaintenanceNotAllowedException {
        if (!needsMaintenance()) {
            throw new MaintenanceNotAllowedException(name + " is already clean.");
        }
        if (!isEmpty()) {
            throw new MaintenanceNotAllowedException(name + " must be empty to be maintained.");
        }
        cleanliness = Cleanliness.GOOD;
    }

    /** Makes the building one level dirtier. */
    public void getDirty() {
        cleanliness = cleanliness.degrade();
    }

    /**
     * Describes the building and the characters inside.
     *
     * @return the description, on several lines
     */
    public String showBuilding() {
        return name + " (" + getClass().getSimpleName() + ")"
                + "\n surface: " + surface + " m2"
                + "\n capacity: " + capacity
                + "\n " + (outdoor ? "outdoor" : "indoor")
                + "\n cleanliness: " + cleanliness
                + "\n characters inside: " + getNumberOfCharacters()
                + showCharacters();
    }

    /**
     * Describes the characters inside, one per line.
     *
     * @return the list of characters, or a line saying the building is empty
     */
    public String showCharacters() {
        if (isEmpty()) {
            return "\n (empty)";
        }
        StringBuilder text = new StringBuilder();
        for (Character character : characters) {
            text.append("\n - ").append(character.describe());
        }
        return text.toString();
    }

    /**
     * Gives the characters inside, read-only.
     *
     * @return an unmodifiable view of the occupants
     */
    public List<Character> getCharacters() {
        return Collections.unmodifiableList(characters);
    }

    /**
     * Gives the number of characters inside.
     *
     * @return the number of occupants
     */
    public int getNumberOfCharacters() {
        return characters.size();
    }

    /**
     * Tells whether nobody is inside.
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return characters.isEmpty();
    }

    /**
     * Tells whether there is no room left.
     *
     * @return {@code true} if the capacity is reached
     */
    public boolean isFull() {
        return characters.size() >= capacity;
    }

    /**
     * Gives the name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Gives the surface.
     *
     * @return the surface in square metres
     */
    public int getSurface() {
        return surface;
    }

    /**
     * Gives the capacity.
     *
     * @return the maximum number of characters
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Tells whether the place is in the open air.
     *
     * @return {@code true} if outdoor
     */
    public boolean isOutdoor() {
        return outdoor;
    }

    /**
     * Gives the cleanliness.
     *
     * @return the current level of cleanliness
     */
    public Cleanliness getCleanliness() {
        return cleanliness;
    }

    private boolean hasMelted(LivingSnowman snowman) {
        if (outdoor) {
            snowman.stayOutdoors();
        } else {
            snowman.stayIndoors();
        }
        return snowman.isMelted();
    }
}
