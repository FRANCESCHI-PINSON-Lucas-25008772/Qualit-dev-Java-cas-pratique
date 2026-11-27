package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Sexe;
import fr.amu.iut.santavillage.model.food.Nourriture;

public final class PersonnageTest {
    private PersonnageTest() {
    }

    public static void main(String[] args) {
        verifiesFoodReducesHunger();
        verifiesRestPreventsEating();
        verifiesMagicIsBounded();
        verifiesRestCanBeEnded();
        System.out.println("Tous les tests du socle personnage sont réussis.");
    }

    private static void verifiesFoodReducesHunger() {
        Personnage personnage = new PersonnageSimple(50, 50);
        personnage.seRestaurer(Nourriture.CHOCOLAT_CHAUD);
        assert personnage.getNiveauFaim() == 35;
        personnage.seRestaurer(Nourriture.GRUauTest.aliment());
        assert personnage.getNiveauFaim() == 15;
    }

    private static void verifiesRestPreventsEating() {
        Personnage personnage = new PersonnageSimple(30, 50);
        personnage.seReposer();
        assert personnage.estAuRepos();

        try {
            personnage.seRestaurer(Nourriture.BISCUIT);
            throw new AssertionError("Un personnage au repos ne devrait pas manger.");
        } catch (IllegalStateException expected) {
            assert personnage.getNiveauFaim() == 30;
        }
    }

    private static void verifiesMagicIsBounded() {
        Personnage personnage = new PersonnageSimple(0, 98);
        personnage.augmenterMagie(10);
        assert personnage.getMagieDeNoel() == 100;
        personnage.diminuerMagie(150);
        assert personnage.getMagieDeNoel() == 0;
    }

    private static void verifiesRestCanBeEnded() {
        Personnage personnage = new PersonnageSimple(0, 0);
        personnage.seReposer();
        personnage.reprendreActivite();
        assert !personnage.estAuRepos();
    }

    private static final class PersonnageSimple extends Personnage {
        private PersonnageSimple(int faim, double magie) {
            super("Test", Sexe.INCONNU, 1, faim, magie);
        }

        @Override
        public void emettreSon() {
        }

        @Override
        public void seDeplacer() {
        }
    }

    private static final class GRUauTest {
        private static Nourriture aliment() {
            return Nourriture.GRUauD_AVOINE;
        }
    }
}
