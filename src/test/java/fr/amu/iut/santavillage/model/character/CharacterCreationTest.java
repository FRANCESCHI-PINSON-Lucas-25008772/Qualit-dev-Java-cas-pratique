package fr.amu.iut.santavillage.model.character;

import fr.amu.iut.santavillage.model.common.Sex;
import fr.amu.iut.santavillage.model.food.Food;

public final class CharacterCreationTest {
    private CharacterCreationTest() {
    }

    public static void main(String[] args) {
        Character lutin = new Character("Pipo", Sex.MASCULIN, 120, 35, 40) {
            @Override
            public void emettreSon() {
                System.out.println(getNom() + " rit : ho ho !");
            }

            @Override
            public void seDeplacer() {
                System.out.println(getNom() + " trottine dans l'atelier.");
            }
        };

        lutin.emettreSon();
        lutin.seDeplacer();
        lutin.seRestaurer(Food.BISCUIT);
        lutin.augmenterMagie(5);
        System.out.printf(
                "%s — faim : %d/100, magie de Noël : %.1f/100%n",
                lutin.getNom(),
                lutin.getNiveauFaim(),
                lutin.getMagieDeNoel());
    }
}
