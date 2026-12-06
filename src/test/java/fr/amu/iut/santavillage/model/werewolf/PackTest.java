package fr.amu.iut.santavillage.model.werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.howl.AggressivenessHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.DominationHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.Howl;
import fr.amu.iut.santavillage.model.werewolf.howl.SubmissionHowl;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests of the pack, on a pack of 8 werewolves whose hierarchy is computed by hand.
 * <p>
 * Total strength 405, so the omega threshold is 70 % of the average (50.6), about 35.4.
 * Males: m1 (80) alpha; others by level: m2 (60) beta, m3 (30) gamma, m4 (young, 40 x 0.6 = 24) delta;
 * then m3, adult and weaker than 35.4, becomes omega.
 * Females: f1 (70) alpha; others by level: f4 (55) beta, f2 (50) gamma, f3 (young, 20 x 0.6 = 12) delta.
 */
class PackTest {

    private Werewolf m1;
    private Werewolf m2;
    private Werewolf m3;
    private Werewolf m4;
    private Werewolf f1;
    private Werewolf f2;
    private Werewolf f3;
    private Werewolf f4;
    private Pack pack;
    private List<Howl> howls;

    private static Werewolf wolf(String name, Gender gender, AgeCategory category, int strength, int impetuosity) {
        return new Werewolf(name, gender, 10, category, strength, impetuosity);
    }

    @BeforeEach
    void setUp() {
        m1 = wolf("m1", Gender.MALE, AgeCategory.ADULT, 80, 20);
        m2 = wolf("m2", Gender.MALE, AgeCategory.ADULT, 60, 40);
        m3 = wolf("m3", Gender.MALE, AgeCategory.ADULT, 30, 20);
        m4 = wolf("m4", Gender.MALE, AgeCategory.YOUNG, 40, 20);
        f1 = wolf("f1", Gender.FEMALE, AgeCategory.ADULT, 70, 20);
        f2 = wolf("f2", Gender.FEMALE, AgeCategory.ADULT, 50, 20);
        f3 = wolf("f3", Gender.FEMALE, AgeCategory.YOUNG, 20, 20);
        f4 = wolf("f4", Gender.FEMALE, AgeCategory.ADULT, 55, 20);
        pack = new Pack("Moon pack", List.of(m1, m2, m3, m4, f1, f2, f3, f4));
        howls = new ArrayList<>();
    }

    @Nested
    @DisplayName("Hiérarchie")
    class Hierarchy {

        @Test
        @DisplayName("La hiérarchie calculée à la main est respectée")
        void hierarchy_matchesHandComputation() {
            assertSame(m1, pack.getCouple().male());
            assertSame(f1, pack.getCouple().female());
            assertEquals(GreekRank.ALPHA, m1.getRank());
            assertEquals(GreekRank.BETA, m2.getRank());
            assertEquals(GreekRank.OMEGA, m3.getRank());
            assertEquals(GreekRank.DELTA, m4.getRank());
            assertEquals(GreekRank.ALPHA, f1.getRank());
            assertEquals(GreekRank.BETA, f4.getRank());
            assertEquals(GreekRank.GAMMA, f2.getRank());
            assertEquals(GreekRank.DELTA, f3.getRank());
            assertSame(pack, m2.getPack());
        }

        @Test
        @DisplayName("Une meute sans adulte de chaque sexe est refusée")
        void packWithoutAdultCouple_isRejected() {
            Werewolf male = wolf("x", Gender.MALE, AgeCategory.ADULT, 50, 20);
            Werewolf youngFemale = wolf("y", Gender.FEMALE, AgeCategory.YOUNG, 50, 20);
            assertThrows(IllegalArgumentException.class, () -> new Pack("Bad", List.of(male, youngFemale)));
            assertThrows(IllegalArgumentException.class, () -> new Pack("Taken", List.of(m1, f1)));
        }

        @Test
        @DisplayName("L'affichage liste la meute et ses lycanthropes, du plus haut rang au plus bas")
        void display_listsByRank() {
            assertTrue(pack.describe().contains("alpha couple: m1 and f1"));
            String text = pack.showWerewolves();
            assertTrue(text.indexOf("m1") < text.indexOf("m2"));
            assertTrue(text.indexOf("m2") < text.indexOf("m3"));
            assertEquals(8, pack.getMembers().size());
        }
    }

    @Nested
    @DisplayName("Domination")
    class Domination {

        @Test
        @DisplayName("Pas de tentative contre la femelle alpha")
        void notAttempted_alphaFemale() {
            assertEquals(DominationResult.NOT_ATTEMPTED, pack.attemptDomination(f4, f1, howls));
            assertTrue(howls.isEmpty());
        }

        @Test
        @DisplayName("Pas de tentative contre plus fort que soi (même avec l'impétuosité)")
        void notAttempted_tooStrong() {
            assertEquals(DominationResult.NOT_ATTEMPTED, pack.attemptDomination(m4, m2, howls));
        }

        @Test
        @DisplayName("Pas de tentative contre un rang inférieur au sien (sauf un oméga)")
        void notAttempted_lowerRank() {
            assertEquals(DominationResult.NOT_ATTEMPTED, pack.attemptDomination(m2, m4, howls));
        }

        @Test
        @DisplayName("Seul un mâle adulte peut défier le mâle alpha")
        void notAttempted_alphaMaleByFemale() {
            Werewolf strongFemale = wolf("amazon", Gender.FEMALE, AgeCategory.ADULT, 90, 0);
            pack.add(strongFemale);
            assertEquals(DominationResult.NOT_ATTEMPTED, pack.attemptDomination(strongFemale, m1, howls));
        }

        @Test
        @DisplayName("Échec : la cible est agressive, le facteur de domination de l'agresseur baisse")
        void failure_targetIsAggressive() {
            assertEquals(DominationResult.FAILURE, pack.attemptDomination(f2, f4, howls));
            assertEquals(-1, f2.getDominationFactor());
            assertEquals(GreekRank.GAMMA, f2.getRank());
            assertEquals(List.of(new DominationHowl(f2, f4), new AggressivenessHowl(f4, f2)), howls);
        }

        @Test
        @DisplayName("Succès : les facteurs évoluent et les rangs sont échangés")
        void success_swapsRanks() {
            for (int i = 0; i < 7; i++) {
                f2.dominate();
            }
            assertEquals(DominationResult.SUCCESS, pack.attemptDomination(f2, f4, howls));
            assertEquals(GreekRank.BETA, f2.getRank());
            assertEquals(GreekRank.GAMMA, f4.getRank());
            assertEquals(8, f2.getDominationFactor());
            assertEquals(-1, f4.getDominationFactor());
            assertEquals(List.of(new DominationHowl(f2, f4), new SubmissionHowl(f4, f2)), howls);
        }

        @Test
        @DisplayName("Succès sur un oméga : pas d'échange de rang")
        void successOnOmega_noSwap() {
            assertEquals(DominationResult.SUCCESS, pack.attemptDomination(m2, m3, howls));
            assertEquals(GreekRank.BETA, m2.getRank());
            assertEquals(GreekRank.OMEGA, m3.getRank());
        }

        @Test
        @DisplayName("Succès sur le mâle alpha : nouveau couple, la femelle alpha garde sa place si elle est la meilleure")
        void successOnAlphaMale_newCouple() {
            for (int i = 0; i < 22; i++) {
                m2.dominate();
            }
            assertEquals(DominationResult.SUCCESS, pack.attemptDomination(m2, m1, howls));
            assertSame(m2, pack.getCouple().male());
            assertSame(f1, pack.getCouple().female());
            assertEquals(GreekRank.ALPHA, m2.getRank());
            assertEquals(GreekRank.BETA, m1.getRank());
        }

        @Test
        @DisplayName("Une femelle déchue du couple prend le rang de son ancien conjoint")
        void fallenFemale_takesFormerMateRank() {
            for (int i = 0; i < 22; i++) {
                m2.dominate();
            }
            for (int i = 0; i < 20; i++) {
                f4.dominate();
            }
            pack.attemptDomination(m2, m1, howls);
            assertSame(f4, pack.getCouple().female());
            assertEquals(GreekRank.ALPHA, f4.getRank());
            assertEquals(GreekRank.BETA, f1.getRank());
        }

        @Test
        @DisplayName("Deux lycanthropes hors de la meute ou identiques : erreur")
        void invalidMembers_areRejected() {
            Werewolf outsider = wolf("out", Gender.MALE, AgeCategory.ADULT, 10, 0);
            assertThrows(IllegalArgumentException.class, () -> pack.attemptDomination(m2, m2, howls));
            assertThrows(IllegalArgumentException.class, () -> pack.attemptDomination(outsider, m2, howls));
        }
    }

    @Nested
    @DisplayName("Évolution de la meute")
    class Evolution {

        @Test
        @DisplayName("Un facteur de domination trop bas fait perdre un rang, sauf au dernier de son sexe")
        void decreaseRanks_exceptLastOfGender() {
            f3.setRank(GreekRank.GAMMA);
            for (int i = 0; i < 3; i++) {
                f2.submit();
            }
            pack.decreaseRanks();
            assertEquals(GreekRank.DELTA, f2.getRank());
            pack.decreaseRanks();
            assertEquals(GreekRank.DELTA, f2.getRank());
            assertEquals(GreekRank.GAMMA, f3.getRank());
        }

        @Test
        @DisplayName("Le couple alpha se reproduit : 1 à 7 jeunes, gamma (car il y a déjà un bêta)")
        void reproduce_addsYoungGammas() {
            List<Werewolf> pups = pack.reproduce(new Random(1), 3);
            assertTrue(pups.size() >= 1 && pups.size() <= 3);
            for (Werewolf pup : pups) {
                assertEquals(AgeCategory.YOUNG, pup.getAgeCategory());
                assertEquals(GreekRank.GAMMA, pup.getRank());
                assertSame(pack, pup.getPack());
            }
            assertEquals(8 + pups.size(), pack.getMembers().size());
        }

        @Test
        @DisplayName("Un nouveau venu prend le rang le plus bas de son sexe")
        void add_takesLowestRank() {
            Werewolf newcomer = wolf("new", Gender.MALE, AgeCategory.ADULT, 45, 20);
            pack.add(newcomer);
            assertEquals(GreekRank.EPSILON, newcomer.getRank());
            assertThrows(IllegalArgumentException.class, () -> pack.add(newcomer));
        }

        @Test
        @DisplayName("Le départ du mâle alpha reconstruit la hiérarchie")
        void removeAlphaMale_rebuildsHierarchy() {
            m1.leavePack();
            assertTrue(m1.isSolitary());
            assertNull(m1.getRank());
            assertSame(m2, pack.getCouple().male());
            assertThrows(IllegalArgumentException.class, () -> pack.remove(m1));
        }

        @Test
        @DisplayName("Sans mâle adulte, la meute n'a plus de couple et se dissout")
        void lastAdultMaleLeaves_packDissolves() {
            Werewolf male = wolf("x", Gender.MALE, AgeCategory.ADULT, 50, 20);
            Werewolf female = wolf("y", Gender.FEMALE, AgeCategory.ADULT, 50, 20);
            Pack small = new Pack("Small", List.of(male, female));
            male.leavePack();
            assertFalse(small.isViable());
            assertTrue(small.describe().contains("no alpha couple"));
            assertEquals(List.of(female), small.dissolve());
            assertTrue(female.isSolitary());
            assertTrue(small.getMembers().isEmpty());
        }
    }
}
