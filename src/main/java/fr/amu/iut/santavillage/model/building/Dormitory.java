package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Humanoid;
import fr.amu.iut.santavillage.model.common.Gender;
import java.util.Objects;

/**
 * Dormitory chalet: humanoids of a single gender come here to rest.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Dormitory extends Building {

    private final Gender gender;

    /**
     * Creates a dormitory.
     *
     * @param name     the name, neither {@code null} nor blank
     * @param surface  the surface in square metres, strictly positive
     * @param capacity the maximum number of characters, not negative
     * @param gender   the only gender allowed (dormitories are not mixed), not {@code null}
     */
    public Dormitory(String name, int surface, int capacity, Gender gender) {
        super(name, surface, capacity, false);
        this.gender = Objects.requireNonNull(gender, "The gender is mandatory.");
    }

    /**
     * Accepts the humanoids of the dormitory's gender.
     *
     * @param character the character
     * @return {@code true} for a humanoid of the right gender
     */
    @Override
    public boolean accepts(Character character) {
        return character instanceof Humanoid && character.getGender() == gender;
    }

    @Override
    protected void applyActivity(Character character) {
        restHere(character);
    }

    @Override
    protected boolean isRestingPlace() {
        return true;
    }

    /**
     * Gives the gender of the dormitory.
     *
     * @return the only gender allowed
     */
    public Gender getGender() {
        return gender;
    }
}
