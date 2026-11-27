package Personnages;
public final class VillageDuPereNoel {
    private VillageDuPereNoel() {
    }

    public static void main(String[] args) {
        Personnage lutin = new Personnage("Pipo", Sexe.MASCULIN, 120, 35, 40) {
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
        lutin.seRestaurer(Nourriture.BISCUIT);
        lutin.augmenterMagie(5);
        System.out.printf(
                "%s — faim : %d/100, magie de Noël : %.1f/100%n",
                lutin.getNom(),
                lutin.getNiveauFaim(),
                lutin.getMagieDeNoel());
    }
}
