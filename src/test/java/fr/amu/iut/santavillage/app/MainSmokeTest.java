package fr.amu.iut.santavillage.app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Smoke test: checks that the build, JUnit and the entry point work together.
 */
class MainSmokeTest {

    @Test
    @DisplayName("Le bandeau contient le nom de l'application")
    void banner_containsTitle() {
        assertTrue(Main.banner().contains(Main.TITLE));
    }

    @Test
    @DisplayName("Le programme démarre sans lever d'exception")
    void main_runsWithoutException() {
        assertDoesNotThrow(() -> Main.main(new String[0]));
    }
}
