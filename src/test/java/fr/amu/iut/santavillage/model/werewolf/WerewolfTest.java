package fr.amu.iut.santavillage.model.werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.howl.AggressivenessHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.BelongingHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.DominationHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.Howl;
import fr.amu.iut.santavillage.model.werewolf.howl.SubmissionHowl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the werewolf characteristics, of the ranks and of the howls.
 */
class WerewolfTest {

    private static Werewolf wolf(String name, Gender gender, AgeCategory category, int strength) {
        return new Werewolf(name, gender, 10, category, strength, 20);
    }

    @Test
    @DisplayName("Un nouveau lycanthrope est solitaire, sans rang, en forme de loup")
    void newWerewolf_isSolitary() {
        Werewolf werewolf = wolf("Fenrir", Gender.MALE, AgeCategory.ADULT, 70);
        assertTrue(werewolf.isSolitary());
        assertNull(werewolf.getRank());
        assertFalse(werewolf.isHumanForm());
        assertEquals(0, werewolf.getDominationFactor());
        assertEquals(20, werewolf.getImpetuosity());
        assertTrue(werewolf.describe().contains("solitary"));
    }

    @Test
    @DisplayName("Force et impétuosité hors bornes sont refusées")
    void invalidValues_areRejected() {
        assertThrows(IllegalArgumentException.class, () -> wolf("A", Gender.MALE, AgeCategory.ADULT, 0));
        assertThrows(IllegalArgumentException.class, () -> wolf("A", Gender.MALE, AgeCategory.ADULT, 101));
        assertThrows(IllegalArgumentException.class,
                () -> new Werewolf("A", Gender.MALE, 1, AgeCategory.ADULT, 50, 101));
    }

    @Test
    @DisplayName("Le niveau dépend de la catégorie d'âge, de la force, de la domination et du rang")
    void level_isComputedFromAllCriteria() {
        Werewolf werewolf = wolf("Fenrir", Gender.MALE, AgeCategory.YOUNG, 50);
        assertEquals(30, werewolf.level());
        werewolf.dominate();
        werewolf.dominate();
        werewolf.submit();
        assertEquals(31, werewolf.level());
        werewolf.setRank(GreekRank.ALPHA);
        assertEquals(31 + 23, werewolf.level());
        werewolf.setRank(GreekRank.OMEGA);
        assertEquals(31, werewolf.level());
    }

    @Test
    @DisplayName("L'impétuosité fait surestimer sa force")
    void impetuosity_overestimatesStrength() {
        Werewolf werewolf = wolf("Fenrir", Gender.MALE, AgeCategory.ADULT, 50);
        assertTrue(werewolf.considersBeatable(wolf("B", Gender.MALE, AgeCategory.ADULT, 60)));
        assertFalse(werewolf.considersBeatable(wolf("C", Gender.MALE, AgeCategory.ADULT, 61)));
    }

    @Test
    @DisplayName("Vieillir : jeune, adulte, vieux, et la force baisse de 20 % en devenant vieux")
    void growOlder_changesCategoryAndStrength() {
        Werewolf werewolf = wolf("Fenrir", Gender.MALE, AgeCategory.YOUNG, 50);
        werewolf.growOlder();
        assertEquals(AgeCategory.ADULT, werewolf.getAgeCategory());
        assertTrue(werewolf.isAdult());
        werewolf.growOlder();
        assertEquals(AgeCategory.OLD, werewolf.getAgeCategory());
        assertEquals(40, werewolf.getStrength());
        werewolf.growOlder();
        assertEquals(40, werewolf.getStrength());
    }

    @Test
    @DisplayName("Forme humaine : admis chez les humanoïdes seulement s'il est solitaire")
    void humanForm_passesAsHumanOnlyWhenSolitary() {
        Werewolf werewolf = wolf("Fenrir", Gender.MALE, AgeCategory.ADULT, 70);
        assertFalse(werewolf.canPassAsHuman());
        werewolf.transformIntoHuman();
        assertTrue(werewolf.canPassAsHuman());
        assertTrue(werewolf.move().contains("human"));
        assertTrue(werewolf.describe().contains("human form"));
        werewolf.transformIntoWolf();
        assertFalse(werewolf.isHumanForm());
        assertTrue(werewolf.move().contains("all fours"));
    }

    @Test
    @DisplayName("Entendre : seul un hurlement d'appartenance de sa meute appelle une réponse")
    void hear_answersOnlyOwnBelongingHowl() {
        Werewolf alphaMale = wolf("Fenrir", Gender.MALE, AgeCategory.ADULT, 80);
        Werewolf alphaFemale = wolf("Luna", Gender.FEMALE, AgeCategory.ADULT, 70);
        Werewolf stranger = wolf("Rogue", Gender.MALE, AgeCategory.ADULT, 60);
        new Pack("Pack", List.of(alphaMale, alphaFemale));

        Optional<Howl> answer = alphaFemale.hear(alphaMale.howl());
        assertEquals(Optional.of(new BelongingHowl(alphaFemale, true)), answer);
        assertEquals(Optional.empty(), alphaFemale.hear(answer.get()));
        assertEquals(Optional.empty(), stranger.hear(alphaMale.howl()));
        assertEquals(Optional.empty(), alphaMale.hear(alphaMale.howl()));
        assertEquals(Optional.empty(), alphaFemale.hear(new DominationHowl(alphaMale, stranger)));
        assertEquals(Optional.empty(), alphaFemale.hear(new SubmissionHowl(stranger, alphaMale)));
        assertEquals(Optional.empty(), alphaFemale.hear(new AggressivenessHowl(alphaMale, stranger)));

        alphaFemale.rest();
        assertFalse(alphaFemale.canHear());
        assertEquals(Optional.empty(), alphaFemale.hear(alphaMale.howl()));
    }

    @Test
    @DisplayName("Chaque hurlement s'affiche")
    void howls_describeThemselves() {
        Werewolf fenrir = wolf("Fenrir", Gender.MALE, AgeCategory.ADULT, 80);
        Werewolf rogue = wolf("Rogue", Gender.MALE, AgeCategory.ADULT, 60);
        assertEquals("Fenrir howls: we are nobody!", fenrir.howl().describe());
        assertEquals("Fenrir answers: we are nobody!", new BelongingHowl(fenrir, true).describe());
        assertEquals("Fenrir howls its domination over Rogue.", new DominationHowl(fenrir, rogue).describe());
        assertEquals("Rogue submits to Fenrir.", new SubmissionHowl(rogue, fenrir).describe());
        assertEquals("Rogue growls aggressively at Fenrir.", new AggressivenessHowl(rogue, fenrir).describe());
    }

    @Test
    @DisplayName("Rangs grecs : ordre, lettre suivante sans jamais devenir oméga")
    void greekRank_orderAndNext() {
        assertTrue(GreekRank.ALPHA.dominates(GreekRank.BETA));
        assertFalse(GreekRank.OMEGA.dominates(GreekRank.PSI));
        assertEquals(GreekRank.GAMMA, GreekRank.BETA.next());
        assertEquals(GreekRank.PSI, GreekRank.PSI.next());
        assertEquals(GreekRank.OMEGA, GreekRank.OMEGA.next());
        assertEquals('α', GreekRank.ALPHA.getSymbol());
        assertEquals('ω', GreekRank.OMEGA.getSymbol());
    }
}
