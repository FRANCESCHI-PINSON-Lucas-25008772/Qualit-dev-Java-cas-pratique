package fr.amu.iut.santavillage.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.common.Gender;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the living snowman melting indoors.
 */
class LivingSnowmanTest {

    private LivingSnowman snowman;

    @BeforeEach
    void setUp() {
        snowman = new LivingSnowman("Olaf", Gender.MALE, 2);
    }

    @Test
    @DisplayName("Le bonhomme de neige fond au 6e tour consécutif en intérieur")
    void melts_afterSixTurnsIndoors() {
        for (int turn = 1; turn < LivingSnowman.MELT_THRESHOLD; turn++) {
            snowman.stayIndoors();
            assertFalse(snowman.isMelted());
        }
        snowman.stayIndoors();
        assertTrue(snowman.isMelted());
    }

    @Test
    @DisplayName("Un tour dehors remet le compteur à zéro")
    void outdoors_resetsCounter() {
        snowman.stayIndoors();
        snowman.stayIndoors();
        assertEquals(2, snowman.getTurnsIndoors());
        snowman.stayOutdoors();
        assertEquals(0, snowman.getTurnsIndoors());
        assertFalse(snowman.isMelted());
    }
}
