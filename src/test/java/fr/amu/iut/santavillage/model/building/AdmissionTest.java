package fr.amu.iut.santavillage.model.building;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.ChristmasFairy;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.LivingSnowman;
import fr.amu.iut.santavillage.model.character.NorthSpirit;
import fr.amu.iut.santavillage.model.character.PostalElf;
import fr.amu.iut.santavillage.model.character.Reindeer;
import fr.amu.iut.santavillage.model.character.VisitingChild;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.Pack;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * "Who is allowed where": every kind of building against every kind of character.
 */
class AdmissionTest {

    /** The 8 kinds of character, all male, in this order. */
    private static final List<Character> CHARACTERS = List.of(
            new Elf("Pipo", Gender.MALE, 120),
            new PostalElf("Lettie", Gender.MALE, 90),
            new ChristmasFairy("Clochette", Gender.MALE, 300),
            new VisitingChild("Leo", Gender.MALE, 8),
            new Reindeer("Rudolph", Gender.MALE, 8),
            new Werewolf("Fenrir", Gender.MALE, 30),
            new LivingSnowman("Olaf", Gender.MALE, 2),
            new NorthSpirit("Boreas", Gender.MALE, 1000));

    /**
     * Each building with the expected answer for each character, in the order of {@link #CHARACTERS}:
     * elf, postal elf, fairy, child, reindeer, werewolf, snowman, North spirit.
     */
    static Stream<Arguments> table() {
        return Stream.of(
                Arguments.of(new SantaHouse(), "--------"),
                Arguments.of(new ClockTower(), "--------"),
                Arguments.of(new Storehouse("Storehouse"), "--------"),
                Arguments.of(new Dormitory("Boys' chalet", 50, 10, Gender.MALE), "XXXX----"),
                Arguments.of(new Dormitory("Girls' chalet", 50, 10, Gender.FEMALE), "--------"),
                Arguments.of(new Enclosure("Enclosure", 100, 10, true), "----XXXX"),
                Arguments.of(new CandyShop("Candy shop", 40, 10, new Storehouse("S")), "XXXXXXXX"),
                Arguments.of(new Workshop("Workshop", 80, 10), "X-XX----"),
                Arguments.of(new PostOffice("Post office", 60, 10), "-X-X----"),
                Arguments.of(new MagicSchool("Magic school", 70, 10), "X-X--XXX"),
                Arguments.of(new ToyShop("Toy shop", 40, 10), "XXXX----"),
                Arguments.of(new Playground("Playground", 200, 10), "X-XX-XXX"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("table")
    @DisplayName("Chaque bâtiment n'accepte que les personnages prévus par le sujet")
    void eachBuilding_acceptsExpectedCharacters(Building building, String expected) {
        StringBuilder actual = new StringBuilder();
        for (Character character : CHARACTERS) {
            actual.append(building.accepts(character) ? 'X' : '-');
        }
        assertEquals(expected, actual.toString());
    }

    @Test
    @DisplayName("Un lycanthrope solitaire en forme humaine va où vont les humanoïdes, pas s'il a une meute")
    void humanFormWerewolf_acceptedWithHumanoidsOnlyIfSolitary() {
        Werewolf werewolf = new Werewolf("Fenrir", Gender.MALE, 30);
        ToyShop toyShop = new ToyShop("Toy shop", 40, 10);
        Dormitory dormitory = new Dormitory("Boys' chalet", 50, 10, Gender.MALE);
        assertFalse(toyShop.accepts(werewolf));
        werewolf.transformIntoHuman();
        assertTrue(toyShop.accepts(werewolf));
        assertTrue(dormitory.accepts(werewolf));
        new Pack("Pack", List.of(werewolf, new Werewolf("Luna", Gender.FEMALE, 30)));
        assertFalse(toyShop.accepts(werewolf));
    }
}
