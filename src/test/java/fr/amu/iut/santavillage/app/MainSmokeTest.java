package fr.amu.iut.santavillage.app;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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
        InputStream stdin = System.in;
        try {
            System.setIn(new ByteArrayInputStream("1\n9\n0\n".getBytes(StandardCharsets.UTF_8)));
            assertDoesNotThrow(() -> Main.main(new String[0]));
        } finally {
            System.setIn(stdin);
        }
    }
}
