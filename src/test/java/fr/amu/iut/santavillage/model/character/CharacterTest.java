package fr.amu.iut.santavillage.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.food.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests of the behaviour shared by all characters, through a {@link Reindeer}
 * ({@link Character} is abstract and sealed, so it cannot be instantiated directly).
 */
class CharacterTest {

    private Character reindeer;

    @BeforeEach
    void setUp() {
        reindeer = new Reindeer("Rudolph", Gender.MALE, 8);
    }

    @Nested
    @DisplayName("Création")
    class Creation {

        @Test
        @DisplayName("Un nouveau personnage est rassasié, reposé, éveillé, avec la magie initiale")
        void newCharacter_hasDefaultState() {
            assertEquals("Rudolph", reindeer.getName());
            assertEquals(Gender.MALE, reindeer.getGender());
            assertEquals(8, reindeer.getAge());
            assertEquals(0, reindeer.getHunger());
            assertEquals(0, reindeer.getFatigue());
            assertEquals(Character.INITIAL_MAGIC, reindeer.getMagic());
            assertFalse(reindeer.isResting());
            assertFalse(reindeer.isNoisy());
        }

        @ParameterizedTest
        @ValueSource(strings = {"", "   "})
        @DisplayName("Un nom vide est refusé")
        void blankName_isRejected(String name) {
            assertThrows(IllegalArgumentException.class, () -> new Reindeer(name, Gender.MALE, 1));
        }

        @Test
        @DisplayName("Un nom ou un sexe absent est refusé")
        void nullNameOrGender_isRejected() {
            assertThrows(NullPointerException.class, () -> new Reindeer(null, Gender.MALE, 1));
            assertThrows(NullPointerException.class, () -> new Reindeer("Dasher", null, 1));
        }

        @Test
        @DisplayName("Un âge négatif est refusé")
        void negativeAge_isRejected() {
            assertThrows(IllegalArgumentException.class, () -> new Reindeer("Dasher", Gender.MALE, -1));
        }
    }

    @Nested
    @DisplayName("Se restaurer")
    class Eat {

        @Test
        @DisplayName("Manger baisse la faim de la valeur nutritive")
        void eat_lowersHunger() {
            reindeer.increaseHunger(30);
            reindeer.eat(Food.HOT_CHOCOLATE);
            assertEquals(30 - Food.HOT_CHOCOLATE.getNutritionalValue(), reindeer.getHunger());
        }

        @Test
        @DisplayName("La faim ne descend pas sous 0")
        void eat_neverGoesBelowZero() {
            reindeer.eat(Food.OATMEAL);
            assertEquals(0, reindeer.getHunger());
        }

        @Test
        @DisplayName("Un personnage qui se repose ne peut pas manger")
        void eat_whileResting_isRejected() {
            reindeer.increaseHunger(30);
            reindeer.rest();
            assertThrows(IllegalStateException.class, () -> reindeer.eat(Food.COOKIE));
            assertEquals(30, reindeer.getHunger());
        }
    }

    @Nested
    @DisplayName("Repos et fatigue")
    class RestAndFatigue {

        @Test
        @DisplayName("Se reposer puis se remettre en activité")
        void rest_thenWakeUp() {
            reindeer.rest();
            assertTrue(reindeer.isResting());
            reindeer.wakeUp();
            assertFalse(reindeer.isResting());
        }

        @Test
        @DisplayName("Récupérer toute sa fatigue réveille le personnage")
        void recoverAll_wakesUp() {
            reindeer.increaseFatigue(20);
            reindeer.rest();
            reindeer.recover(10);
            assertTrue(reindeer.isResting());
            reindeer.recover(15);
            assertEquals(0, reindeer.getFatigue());
            assertFalse(reindeer.isResting());
        }

        @Test
        @DisplayName("Épuisé et affamé à partir des seuils")
        void thresholds_exhaustedAndStarving() {
            reindeer.increaseFatigue(Character.EXHAUSTED_THRESHOLD - 1);
            reindeer.increaseHunger(Character.STARVING_THRESHOLD - 1);
            assertFalse(reindeer.isExhausted());
            assertFalse(reindeer.isStarving());
            reindeer.increaseFatigue(1);
            reindeer.increaseHunger(1);
            assertTrue(reindeer.isExhausted());
            assertTrue(reindeer.isStarving());
        }

        @Test
        @DisplayName("Les jauges restent bornées à 100")
        void gauges_neverExceedMax() {
            reindeer.increaseFatigue(500);
            reindeer.increaseHunger(500);
            assertEquals(Character.MAX_GAUGE, reindeer.getFatigue());
            assertEquals(Character.MAX_GAUGE, reindeer.getHunger());
        }
    }

    @Nested
    @DisplayName("Magie de Noël")
    class Magic {

        @Test
        @DisplayName("La magie augmente et baisse en restant entre 0 et 100")
        void magic_isBounded() {
            reindeer.increaseMagic(30);
            assertEquals(80, reindeer.getMagic());
            reindeer.increaseMagic(30);
            assertEquals(Character.MAX_GAUGE, reindeer.getMagic());
            reindeer.decreaseMagic(150);
            assertEquals(Character.MIN_GAUGE, reindeer.getMagic());
        }

        @Test
        @DisplayName("Une quantité négative est refusée")
        void negativeAmount_isRejected() {
            assertThrows(IllegalArgumentException.class, () -> reindeer.increaseMagic(-1));
            assertThrows(IllegalArgumentException.class, () -> reindeer.decreaseMagic(-1));
            assertThrows(IllegalArgumentException.class, () -> reindeer.increaseHunger(-1));
            assertThrows(IllegalArgumentException.class, () -> reindeer.increaseFatigue(-1));
            assertThrows(IllegalArgumentException.class, () -> reindeer.recover(-1));
        }

        @Test
        @DisplayName("Par défaut, la magie comptée pour le village est la magie du personnage")
        void effectiveMagic_isMagicByDefault() {
            assertEquals(reindeer.getMagic(), reindeer.effectiveMagic());
        }
    }

    @Nested
    @DisplayName("Son, déplacement, description")
    class SoundAndDescription {

        @Test
        @DisplayName("Émettre un son rend bruyant jusqu'au tour suivant")
        void makeSound_makesNoisyUntilNextTurn() {
            assertTrue(reindeer.makeSound().startsWith("Rudolph: "));
            assertTrue(reindeer.isNoisy());
            reindeer.newTurn();
            assertFalse(reindeer.isNoisy());
        }

        @Test
        @DisplayName("La description contient toutes les caractéristiques")
        void describe_containsCharacteristics() {
            reindeer.rest();
            String description = reindeer.describe();
            assertTrue(description.contains("Rudolph"));
            assertTrue(description.contains("Reindeer"));
            assertTrue(description.contains("MALE"));
            assertTrue(description.contains("magic 50"));
            assertTrue(description.contains("resting"));
            assertEquals(description, reindeer.toString());
        }
    }
}
