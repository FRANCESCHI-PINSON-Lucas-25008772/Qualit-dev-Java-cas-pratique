package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Sex;
import fr.amu.iut.santavillage.model.food.Food;

public final class CharacterTest {
    private CharacterTest() {
    }

    public static void main(String[] args) {
        verifiesFoodReducesHunger();
        verifiesRestPreventsEating();
        verifiesMagicIsBounded();
        verifiesRestCanBeEnded();
        System.out.println("Tous les tests du socle personnage sont réussis.");
    }

    private static void verifiesFoodReducesHunger() {
        Character personnage = new PersonnageSimple(50, 50);
        personnage.seRestaurer(Food.CHOCOLAT_CHAUD);
        assert personnage.getNiveauFaim() == 35;
        personnage.seRestaurer(GRUauTest.aliment());
        assert personnage.getNiveauFaim() == 15;
    }

    private static void verifiesRestPreventsEating() {
        Character personnage = new PersonnageSimple(30, 50);
        personnage.seReposer();
        assert personnage.estAuRepos();

        try {
            personnage.seRestaurer(Food.BISCUIT);
            throw new AssertionError("Un personnage au repos ne devrait pas manger.");
        } catch (IllegalStateException expected) {
            assert personnage.getNiveauFaim() == 30;
        }
    }

    private static void verifiesMagicIsBounded() {
        Character personnage = new PersonnageSimple(0, 98);
        personnage.augmenterMagie(10);
        assert personnage.getMagieDeNoel() == 100;
        personnage.diminuerMagie(150);
        assert personnage.getMagieDeNoel() == 0;
    }

    private static void verifiesRestCanBeEnded() {
        Character personnage = new PersonnageSimple(0, 0);
        personnage.seReposer();
        personnage.reprendreActivite();
        assert !personnage.estAuRepos();
    }

    private static final class PersonnageSimple extends Character {
        private PersonnageSimple(int faim, double magie) {
            super("Test", Sex.INCONNU, 1, faim, magie);
        }

        @Override
        public void emettreSon() {
        }

        @Override
        public void seDeplacer() {
        }
    }

    private static final class GRUauTest {
        private static Food aliment() {
            return Food.GRUAU_D_AVOINE;
        }
    }
}
