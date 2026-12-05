package fr.amu.iut.santavillage.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.behavior.Entertainer;
import fr.amu.iut.santavillage.model.behavior.Fantastic;
import fr.amu.iut.santavillage.model.behavior.Worker;
import fr.amu.iut.santavillage.model.common.Gender;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Checks, for each of the 8 kinds of character, the family and the activities required by the subject,
 * and the effects of an activity.
 */
class CharacterTypesTest {

    /** Each kind of character with: is humanoid, works, has fun, is fantastic. */
    static Stream<Arguments> allKinds() {
        return Stream.of(
                Arguments.of(new Elf("Pipo", Gender.MALE, 120), true, true, true, true),
                Arguments.of(new PostalElf("Lettie", Gender.FEMALE, 90), true, true, false, false),
                Arguments.of(new ChristmasFairy("Clochette", Gender.FEMALE, 300), true, true, false, true),
                Arguments.of(new VisitingChild("Lea", Gender.FEMALE, 8), true, false, true, false),
                Arguments.of(new Reindeer("Rudolph", Gender.MALE, 8), false, false, false, false),
                Arguments.of(new Werewolf("Fenrir", Gender.MALE, 30), false, false, false, true),
                Arguments.of(new LivingSnowman("Olaf", Gender.MALE, 2), false, false, false, true),
                Arguments.of(new NorthSpirit("Aurora", Gender.FEMALE, 1000), false, false, false, true));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("allKinds")
    @DisplayName("Chaque type a la bonne famille et les bonnes activités")
    void eachKind_hasExpectedFamilyAndActivities(Character character, boolean humanoid, boolean worker,
                                                 boolean entertainer, boolean fantastic) {
        assertEquals(humanoid, character instanceof Humanoid);
        assertEquals(!humanoid, character instanceof Creature);
        assertEquals(worker, character instanceof Worker);
        assertEquals(entertainer, character instanceof Entertainer);
        assertEquals(fantastic, character instanceof Fantastic);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("allKinds")
    @DisplayName("Chaque type émet son propre son et se déplace")
    void eachKind_hasSoundAndMove(Character character) {
        assertTrue(character.makeSound().length() > character.getName().length() + 2);
        assertTrue(character.move().startsWith(character.getName()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("allKinds")
    @DisplayName("Chaque activité propre augmente la magie, la fatigue et la faim")
    void eachActivity_raisesMagicFatigueAndHunger(Character character) {
        if (character instanceof Worker worker) {
            assertActivityEffects(character, worker::work);
        }
        if (character instanceof Entertainer entertainer) {
            assertActivityEffects(character, entertainer::haveFun);
        }
        if (character instanceof Fantastic fantastic) {
            assertActivityEffects(character, fantastic::behaveFantastically);
        }
    }

    private static void assertActivityEffects(Character character, BooleanSupplier activity) {
        int magic = character.getMagic();
        int fatigue = character.getFatigue();
        int hunger = character.getHunger();
        assertTrue(activity.getAsBoolean());
        assertEquals(magic + Character.ACTIVITY_MAGIC_GAIN, character.getMagic());
        assertEquals(fatigue + Character.ACTIVITY_FATIGUE_COST, character.getFatigue());
        assertEquals(hunger + Character.ACTIVITY_HUNGER_COST, character.getHunger());
    }

    @Test
    @DisplayName("Un personnage qui se repose ou est épuisé ne fait aucune activité")
    void restingOrExhausted_doesNothing() {
        Elf elf = new Elf("Pipo", Gender.MALE, 120);
        elf.rest();
        assertFalse(elf.work());
        assertEquals(Character.INITIAL_MAGIC, elf.getMagic());

        elf.wakeUp();
        elf.increaseFatigue(Character.EXHAUSTED_THRESHOLD);
        assertFalse(elf.haveFun());
        assertEquals(Character.INITIAL_MAGIC, elf.getMagic());
    }

    @Test
    @DisplayName("Travailler marque l'humanoïde au travail jusqu'au tour suivant")
    void work_marksWorkingUntilNextTurn() {
        PostalElf postalElf = new PostalElf("Lettie", Gender.FEMALE, 90);
        assertFalse(postalElf.isWorking());
        postalElf.work();
        assertTrue(postalElf.isWorking());
        postalElf.newTurn();
        assertFalse(postalElf.isWorking());
    }

    @Test
    @DisplayName("La magie d'un enfant visiteur compte double")
    void visitingChild_magicCountsDouble() {
        VisitingChild child = new VisitingChild("Lea", Gender.FEMALE, 8);
        assertEquals(2 * child.getMagic(), child.effectiveMagic());
    }
}
