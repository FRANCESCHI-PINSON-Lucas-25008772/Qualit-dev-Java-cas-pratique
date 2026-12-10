package fr.amu.iut.santavillage.factory;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.building.CandyShop;
import fr.amu.iut.santavillage.model.building.Dormitory;
import fr.amu.iut.santavillage.model.building.Enclosure;
import fr.amu.iut.santavillage.model.building.MagicSchool;
import fr.amu.iut.santavillage.model.building.Playground;
import fr.amu.iut.santavillage.model.building.PostOffice;
import fr.amu.iut.santavillage.model.building.Storehouse;
import fr.amu.iut.santavillage.model.building.ToyShop;
import fr.amu.iut.santavillage.model.building.Workshop;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.model.werewolf.Colony;
import fr.amu.iut.santavillage.simulation.Difficulty;
import fr.amu.iut.santavillage.simulation.Simulation;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Builds a ready-to-play village and its simulation.
 * <p>
 * Design: Factory. The starting village (its buildings, its inhabitants and the thresholds of the game)
 * is described in one place, and the console or graphical interfaces only ask for a simulation.
 *
 * @author Lucas Franceschi--Pinson
 * @version 1.0
 */
public final class VillageFactory {

    /** Maximum surface of the default village, in square metres. */
    public static final int MAX_SURFACE = 2000;
    /** Maximum capacity of the default village. */
    public static final int MAX_CAPACITY = 120;
    /** Quantity of each food in the storehouse at the start. */
    public static final int INITIAL_STOCK = 20;
    private final RandomGenerator random;
    private final CharacterFactory characters;

    /**
     * Creates a factory.
     *
     * @param random the source of randomness of the village and of its simulation, not {@code null}
     */
    public VillageFactory(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "The random generator is mandatory.");
        this.characters = new CharacterFactory(random);
    }

    /**
     * Creates the default village, with its buildings and its inhabitants.
     *
     * @return a new village
     */
    public Village createVillage() {
        Village village = new Village(MAX_SURFACE, MAX_CAPACITY);
        try {
            Storehouse storehouse = add(village, new Storehouse("Storehouse"));
            for (Food food : Food.values()) {
                storehouse.add(food, INITIAL_STOCK);
            }
            add(village, new Dormitory("Boys' chalet", 60, 10, Gender.MALE));
            add(village, new Dormitory("Girls' chalet", 60, 10, Gender.FEMALE));
            Workshop workshop = add(village, new Workshop("Toy workshop", 80, 12));
            PostOffice postOffice = add(village, new PostOffice("Post office", 50, 6));
            add(village, new CandyShop("Candy shop", 50, 10, storehouse));
            MagicSchool school = add(village, new MagicSchool("Magic school", 60, 10));
            ToyShop toyShop = add(village, new ToyShop("Toy shop", 50, 10));
            add(village, new Playground("Playground", 100, 12));
            Enclosure stable = add(village, new Enclosure("Reindeer stable", 120, 8, true));
            Enclosure forest = add(village, new Enclosure("Dark forest", 150, 10, true));
            Enclosure garden = add(village, new Enclosure("Snow garden", 60, 6, true));
            populate(workshop, CharacterType.ELF, 6);
            populate(workshop, CharacterType.CHRISTMAS_FAIRY, 3);
            populate(postOffice, CharacterType.POSTAL_ELF, 3);
            populate(toyShop, CharacterType.VISITING_CHILD, 4);
            populate(stable, CharacterType.REINDEER, 4);
            populate(garden, CharacterType.LIVING_SNOWMAN, 2);
            populate(school, CharacterType.NORTH_SPIRIT, 2);
            for (Gender gender : Gender.values()) {
                forest.addCharacter(characters.createRandom(CharacterType.WEREWOLF, gender));
                forest.addCharacter(characters.createRandom(CharacterType.WEREWOLF, gender));
            }
        } catch (VillageException e) {
            throw new IllegalStateException("The default village is inconsistent: " + e.getMessage(), e);
        }
        return village;
    }

    /**
     * Creates a simulation of the default village in normal difficulty.
     *
     * @return a new simulation, to close at the end of the game
     */
    public Simulation createSimulation() {
        return createSimulation(Difficulty.NORMAL);
    }

    /**
     * Creates a simulation of the default village, with the default events of a difficulty. The thresholds
     * depend on the initial magic of the village and on the difficulty.
     *
     * @param difficulty the difficulty, not {@code null}
     * @return a new simulation, to close at the end of the game
     */
    public Simulation createSimulation(Difficulty difficulty) {
        Objects.requireNonNull(difficulty, "The difficulty is mandatory.");
        Village village = createVillage();
        int initialMagic = village.countMagic();
        return new Simulation(village, new Colony(), random, Simulation.defaultEvents(difficulty),
                (int) Math.round(initialMagic * difficulty.getWinRatio()),
                (int) Math.round(initialMagic * difficulty.getLoseRatio()));
    }

    /**
     * Gives the factory used for the characters.
     *
     * @return the character factory
     */
    public CharacterFactory getCharacterFactory() {
        return characters;
    }

    private static <B extends Building> B add(Village village, B building) throws VillageException {
        village.addBuilding(building);
        return building;
    }

    private void populate(Building building, CharacterType type, int number) throws VillageException {
        for (int i = 0; i < number; i++) {
            building.addCharacter(characters.createRandom(type));
        }
    }
}
