package fr.amu.iut.santavillage.factory;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.AgeCategory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Creates the characters of the village.
 * <p>
 * Design: Factory. The rest of the application asks for a {@link CharacterType} and never calls the
 * constructors of the characters, so adding a kind of character only changes this package. Random
 * characters get a name from a list, numbered when it was already used, and an age in the plausible
 * range of their kind.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class CharacterFactory {

    private static final List<String> NAMES = List.of("Alabaster", "Bushy", "Pepper", "Shinny", "Sugarplum",
            "Wunorse", "Holly", "Jingle", "Tinsel", "Nutmeg", "Clove", "Frost", "Ivy", "Juniper", "Maple",
            "Noel", "Pine", "Sparkle", "Twinkle", "Wren");

    private final RandomGenerator random;
    private final Map<String, Integer> usedNames = new HashMap<>();

    /**
     * Creates a factory.
     *
     * @param random the source of randomness for the random characters, not {@code null}
     */
    public CharacterFactory(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "The random generator is mandatory.");
    }

    /**
     * Creates a character.
     *
     * @param type   the kind of character, not {@code null}
     * @param name   the name, neither {@code null} nor blank
     * @param gender the gender, not {@code null}
     * @param age    the age, not negative
     * @return the new character
     */
    public Character create(CharacterType type, String name, Gender gender, int age) {
        Objects.requireNonNull(type, "The type is mandatory.");
        return type.newCharacter(name, gender, age);
    }

    /**
     * Creates a character with a random name, gender and age.
     *
     * @param type the kind of character, not {@code null}
     * @return the new character
     */
    public Character createRandom(CharacterType type) {
        Gender gender = random.nextBoolean() ? Gender.MALE : Gender.FEMALE;
        return createRandom(type, gender);
    }

    /**
     * Creates a character of a given gender, with a random name and age. A werewolf also gets a random
     * strength and impetuosity.
     *
     * @param type   the kind of character, not {@code null}
     * @param gender the gender, not {@code null}
     * @return the new character
     */
    public Character createRandom(CharacterType type, Gender gender) {
        Objects.requireNonNull(type, "The type is mandatory.");
        String name = nextName();
        int age = random.nextInt(type.getMinAge(), type.getMaxAge() + 1);
        if (type == CharacterType.WEREWOLF) {
            return new Werewolf(name, gender, age, AgeCategory.ADULT, random.nextInt(30, Werewolf.MAX_STRENGTH + 1),
                    random.nextInt(0, 51));
        }
        return create(type, name, gender, age);
    }

    private String nextName() {
        String base = NAMES.get(random.nextInt(NAMES.size()));
        int count = usedNames.merge(base, 1, Integer::sum);
        return count == 1 ? base : base + " " + count;
    }
}
