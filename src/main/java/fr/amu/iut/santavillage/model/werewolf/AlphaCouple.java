package fr.amu.iut.santavillage.model.werewolf;

import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.random.RandomGenerator;

/**
 * Alpha couple: the male and the female leading a pack, the only couple allowed to reproduce.
 *
 * @param male   the alpha male
 * @param female the alpha female
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public record AlphaCouple(Werewolf male, Werewolf female) {

    /** Maximum number of pups in a litter. */
    public static final int MAX_LITTER = 7;

    private static final AtomicInteger PUP_COUNTER = new AtomicInteger();

    /**
     * Checks the couple: a male and a female.
     *
     * @throws IllegalArgumentException if the genders are wrong
     */
    public AlphaCouple {
        Objects.requireNonNull(male, "The male is mandatory.");
        Objects.requireNonNull(female, "The female is mandatory.");
        if (male.getGender() != Gender.MALE || female.getGender() != Gender.FEMALE) {
            throw new IllegalArgumentException("An alpha couple is a male and a female.");
        }
    }

    /**
     * Gives birth to a litter of 1 to {@value #MAX_LITTER} young werewolves, limited by the room left.
     *
     * @param random    the source of randomness
     * @param maxNumber the maximum number of pups (room left in the enclosure)
     * @return the new young werewolves, solitary for now, possibly empty
     */
    public List<Werewolf> reproduce(RandomGenerator random, int maxNumber) {
        int number = Math.min(random.nextInt(1, MAX_LITTER + 1), maxNumber);
        List<Werewolf> pups = new ArrayList<>();
        for (int i = 0; i < number; i++) {
            Gender gender = random.nextBoolean() ? Gender.MALE : Gender.FEMALE;
            String name = "Pup " + PUP_COUNTER.incrementAndGet() + " of " + female.getName();
            pups.add(new Werewolf(name, gender, 0, AgeCategory.YOUNG, random.nextInt(10, 41), random.nextInt(0, 51)));
        }
        return pups;
    }

    /**
     * Describes the couple.
     *
     * @return the names of the alpha male and female
     */
    public String describe() {
        return "alpha couple: " + male.getName() + " and " + female.getName();
    }
}
