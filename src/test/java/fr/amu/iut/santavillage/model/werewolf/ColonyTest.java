package fr.amu.iut.santavillage.model.werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.building.Enclosure;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.howl.BelongingHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.Howl;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the colony.
 */
class ColonyTest {

    /** Random generator that always draws 0: every chance happens, every index is 0. */
    private static final RandomGenerator ALWAYS = () -> 0L;
    /** Random generator that always draws almost 1: no chance ever happens. */
    private static final RandomGenerator NEVER = () -> -1L;

    private Colony colony;
    private Enclosure enclosure;

    @BeforeEach
    void setUp() {
        colony = new Colony();
        enclosure = new Enclosure("North enclosure", 200, 20, true);
    }

    private Werewolf addWolf(Enclosure place, String name, Gender gender, int strength) throws VillageException {
        Werewolf werewolf = new Werewolf(name, gender, 10, AgeCategory.ADULT, strength, 20);
        place.addCharacter(werewolf);
        return werewolf;
    }

    @Test
    @DisplayName("Une meute est fondée dès qu'un mâle et une femelle solitaires sont dans un enclos sans meute")
    void createPacks_whenMaleAndFemaleSolitary() throws VillageException {
        addWolf(enclosure, "Fenrir", Gender.MALE, 80);
        assertTrue(colony.createPacks(List.of(enclosure)).isEmpty());
        assertNull(colony.getPackOf(enclosure));

        addWolf(enclosure, "Luna", Gender.FEMALE, 70);
        List<String> events = colony.createPacks(List.of(enclosure));
        assertEquals(1, events.size());
        assertNotNull(colony.getPackOf(enclosure));

        addWolf(enclosure, "Rogue", Gender.MALE, 50);
        addWolf(enclosure, "Shadow", Gender.FEMALE, 50);
        colony.createPacks(List.of(enclosure));
        assertEquals(1, colony.getPacks().size());
    }

    @Test
    @DisplayName("Hurlement d'appartenance dans une meute de 5 : exactement 4 réponses, qui n'appellent pas de réponse")
    void belongingHowl_answeredOnceByEachMember() throws VillageException {
        Werewolf first = addWolf(enclosure, "A", Gender.MALE, 80);
        addWolf(enclosure, "B", Gender.FEMALE, 70);
        addWolf(enclosure, "C", Gender.MALE, 60);
        addWolf(enclosure, "D", Gender.FEMALE, 60);
        Werewolf sleeper = addWolf(enclosure, "E", Gender.MALE, 50);
        colony.createPacks(List.of(enclosure));

        List<Howl> howls = colony.broadcast(first.howl(), NEVER);
        assertEquals(5, howls.size());
        for (Howl howl : howls.subList(1, 5)) {
            assertTrue(((BelongingHowl) howl).response());
        }

        sleeper.rest();
        assertEquals(4, colony.broadcast(first.howl(), NEVER).size());
    }

    @Test
    @DisplayName("Une autre meute peut répondre par son propre hurlement")
    void otherPack_mayAnswer() throws VillageException {
        Werewolf first = addWolf(enclosure, "A", Gender.MALE, 80);
        addWolf(enclosure, "B", Gender.FEMALE, 70);
        Enclosure other = new Enclosure("South enclosure", 200, 20, false);
        Werewolf otherAlpha = addWolf(other, "X", Gender.MALE, 80);
        addWolf(other, "Y", Gender.FEMALE, 70);
        colony.createPacks(List.of(enclosure, other));

        List<Howl> howls = colony.broadcast(first.howl(), ALWAYS);
        assertTrue(howls.contains(new BelongingHowl(otherAlpha, true)));
        assertEquals(2, colony.broadcast(first.howl(), NEVER).size());
        assertTrue(colony.showAllWerewolves().contains("Pack of South enclosure"));
    }

    @Test
    @DisplayName("Un lycanthrope transformé en humain peut quitter définitivement le village")
    void transformation_mayLeaveVillage() throws VillageException {
        addWolf(enclosure, "Fenrir", Gender.MALE, 80);
        List<String> events = colony.tick(List.of(enclosure), ALWAYS);
        assertTrue(events.contains("Fenrir transforms into a human."));
        assertTrue(events.contains("Fenrir leaves the village for good."));
        assertTrue(enclosure.isEmpty());
    }

    @Test
    @DisplayName("Sans tirage favorable, rien ne change sauf la fondation des meutes")
    void tick_withoutChance_onlyFoundsPacks() throws VillageException {
        addWolf(enclosure, "Fenrir", Gender.MALE, 80);
        addWolf(enclosure, "Luna", Gender.FEMALE, 70);
        assertEquals("No pack in the village.\n", colony.showAllWerewolves());
        List<String> events = colony.tick(List.of(enclosure), NEVER);
        assertEquals(1, events.size());
        assertFalse(colony.isMatingSeason());
    }

    @Test
    @DisplayName("La saison des amours donne des petits, dans la limite de la place de l'enclos")
    void matingSeason_givesPupsWithinRoom() throws VillageException {
        Enclosure small = new Enclosure("Small enclosure", 50, 3, true);
        addWolf(small, "Fenrir", Gender.MALE, 80);
        addWolf(small, "Luna", Gender.FEMALE, 70);
        for (int turn = 1; turn < Colony.MATING_SEASON_PERIOD; turn++) {
            colony.tick(List.of(small), NEVER);
        }
        List<String> events = colony.tick(List.of(small), new Random(3));
        assertTrue(colony.isMatingSeason());
        assertTrue(events.stream().anyMatch(event -> event.contains("new pup")));
        assertTrue(small.getNumberOfCharacters() <= 3);
    }

    @Test
    @DisplayName("500 tours aléatoires : pas d'erreur, au plus une meute par enclos, toujours avec un couple")
    void manyRandomTurns_keepInvariants() throws VillageException {
        Enclosure other = new Enclosure("South enclosure", 200, 20, false);
        for (int i = 0; i < 4; i++) {
            addWolf(enclosure, "N" + i, i % 2 == 0 ? Gender.MALE : Gender.FEMALE, 30 + 10 * i);
            addWolf(other, "S" + i, i % 2 == 0 ? Gender.FEMALE : Gender.MALE, 35 + 10 * i);
        }
        List<Building> buildings = List.of(enclosure, other);
        Random random = new Random(42);
        for (int turn = 0; turn < 500; turn++) {
            colony.tick(buildings, random);
            assertTrue(colony.getPacks().size() <= 2);
            for (Pack pack : colony.getPacks()) {
                if (pack.isViable()) {
                    assertTrue(pack.getMembers().contains(pack.getCouple().male()));
                    assertTrue(pack.getMembers().contains(pack.getCouple().female()));
                    assertEquals(GreekRank.ALPHA, pack.getCouple().male().getRank());
                    assertEquals(GreekRank.ALPHA, pack.getCouple().female().getRank());
                }
                for (Werewolf member : pack.getMembers()) {
                    assertEquals(pack, member.getPack());
                    assertNotNull(member.getRank());
                }
            }
        }
    }
}
