package fr.amu.iut.santavillage.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Elf;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.simulation.Difficulty;
import fr.amu.iut.santavillage.simulation.GameState;
import fr.amu.iut.santavillage.simulation.Simulation;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FactoryTest {

    private final CharacterFactory factory = new CharacterFactory(new Random(5));

    @ParameterizedTest
    @EnumSource(CharacterType.class)
    @DisplayName("Chaque type crée un personnage d'un âge plausible")
    void createRandom_everyType(CharacterType type) {
        Character character = factory.createRandom(type);
        assertEquals(type.getLabel().replace(" ", "").toLowerCase(), character.getClass().getSimpleName().toLowerCase());
        assertTrue(character.getAge() >= type.getMinAge() && character.getAge() <= type.getMaxAge());
    }

    @Test
    @DisplayName("Un personnage créé explicitement garde ses caractéristiques")
    void create_keepsCharacteristics() {
        Character elf = factory.create(CharacterType.ELF, "Pippin", Gender.MALE, 120);
        assertInstanceOf(Elf.class, elf);
        assertEquals("Pippin", elf.getName());
        assertEquals(120, elf.getAge());
    }

    @Test
    @DisplayName("Les noms aléatoires ne se répètent jamais")
    void createRandom_uniqueNames() {
        Set<String> names = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            assertTrue(names.add(factory.createRandom(CharacterType.ELF).getName()));
        }
    }

    @Test
    @DisplayName("Le village par défaut est peuplé, avec deux couples de lycanthropes adultes")
    void createVillage_populated() {
        Village village = new VillageFactory(new Random(1)).createVillage();
        assertEquals(28, village.countCharacters());
        long werewolves = village.getAllCharacters().stream().filter(Werewolf.class::isInstance).count();
        assertEquals(4, werewolves);
        assertTrue(village.getTotalCapacity() <= VillageFactory.MAX_CAPACITY);
    }

    @Test
    @DisplayName("Les seuils de la partie encadrent la magie initiale")
    void createSimulation_thresholdsAroundInitialMagic() {
        try (Simulation simulation = new VillageFactory(new Random(1)).createSimulation()) {
            int magic = simulation.getVillage().countMagic();
            assertTrue(simulation.getLoseThreshold() < magic && magic < simulation.getWinThreshold());
            assertEquals(GameState.RUNNING, simulation.nextTurn().state());
            assertNotEquals(0, simulation.getColony().getPacks().size());
        }
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Plus la difficulté est élevée, plus les seuils sont exigeants")
    void createSimulation_thresholdsFollowDifficulty(Difficulty difficulty) {
        try (Simulation simulation = new VillageFactory(new Random(1)).createSimulation(difficulty)) {
            int magic = simulation.getVillage().countMagic();
            assertEquals(Math.round(magic * difficulty.getWinRatio()), simulation.getWinThreshold());
            assertEquals(Math.round(magic * difficulty.getLoseRatio()), simulation.getLoseThreshold());
        }
        assertTrue(Difficulty.HARD.getWinRatio() > Difficulty.EASY.getWinRatio());
        assertTrue(Difficulty.HARD.getMagicDecay() >= Difficulty.EASY.getMagicDecay());
    }
}
