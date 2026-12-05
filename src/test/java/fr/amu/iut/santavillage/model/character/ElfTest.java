package fr.amu.iut.santavillage.model.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.behavior.Prank;
import fr.amu.iut.santavillage.model.common.Gender;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the prankster elf.
 */
class ElfTest {

    private Elf elf;

    @BeforeEach
    void setUp() {
        elf = new Elf("Pipo", Gender.MALE, 120);
    }

    @Test
    @DisplayName("Un lutin farceur le reste pendant 3 tours")
    void prankster_lastsThreeTurns() {
        assertFalse(elf.isPrankster());
        elf.becomePrankster();
        for (int turn = 0; turn < Elf.PRANKSTER_DURATION; turn++) {
            assertTrue(elf.isPrankster());
            assertTrue(elf.describe().contains("prankster"));
            elf.newTurn();
        }
        assertFalse(elf.isPrankster());
        elf.newTurn();
        assertFalse(elf.isPrankster());
    }

    @Test
    @DisplayName("Une farce réjouit les humanoïdes qui ne travaillent pas et agace les créatures")
    void prank_affectsWitnesses() {
        PostalElf idle = new PostalElf("Idle", Gender.FEMALE, 50);
        PostalElf busy = new PostalElf("Busy", Gender.MALE, 50);
        busy.work();
        int busyMagic = busy.getMagic();
        Reindeer reindeer = new Reindeer("Rudolph", Gender.MALE, 8);

        elf.becomePrankster();
        String text = elf.playPrank(Prank.GOOGLY_EYES, List.of(elf, idle, busy, reindeer));

        assertEquals("Pipo plays a prank: googly eyes!", text);
        assertEquals(Character.INITIAL_MAGIC + Elf.PRANK_HUMANOID_GAIN, idle.getMagic());
        assertEquals(busyMagic, busy.getMagic());
        assertEquals(Character.INITIAL_MAGIC - Elf.PRANK_CREATURE_LOSS, reindeer.getMagic());
        assertEquals(Character.INITIAL_MAGIC, elf.getMagic());
    }

    @Test
    @DisplayName("Un lutin qui n'est pas farceur ne peut pas faire de farce")
    void prank_whenNotPrankster_isRejected() {
        assertThrows(IllegalStateException.class, () -> elf.playPrank(Prank.ZIP_LINE, List.of()));
    }
}
