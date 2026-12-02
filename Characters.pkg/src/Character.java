package Characters;
import java.util.Objects;

public abstract class Character {
    private static final int VALEUR_MINIMALE = 0;
    private static final int VALEUR_MAXIMALE = 100;

    private final String nom;
    private final Sex sexe;
    private final Race race;
    private final int age;
    private int niveauFaim;
    private boolean auRepos;
    private double magieDeNoel;

    protected Character(
            String nom,
            Sex sexe,
            Race race,
            int age,
            int niveauFaim,
            double magieDeNoel) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("L'âge ne peut pas être négatif.");
        }
        verifierPourcentage(niveauFaim, "Le niveau de faim");
        verifierMagie(magieDeNoel);

        this.nom = nom;
        this.sexe = Objects.requireNonNull(sexe, "Le sexe est obligatoire.");
        this.race = Objects.requireNonNull(race, "La race est obligatoire.");
        this.age = age;
        this.niveauFaim = niveauFaim;
        this.magieDeNoel = magieDeNoel;
    }

    public String emettreSon(){
        return "ouch";
    };

    public abstract void seDeplacer();

    public void seRestaurer(Food nourriture) {
        Objects.requireNonNull(nourriture, "La nourriture est obligatoire.");
        if (auRepos) {
            throw new IllegalStateException("Un personnage au repos ne peut pas se restaurer.");
        }
        niveauFaim = Math.max(
                VALEUR_MINIMALE,
                niveauFaim - nourriture.getApportNutritif());
    }

    public void seReposer() {
        auRepos = true;
    }

    public void reprendreActivite() {
        auRepos = false;
    }

    public void augmenterMagie(double quantite) {
        verifierQuantiteMagie(quantite);
        modifierMagie(quantite);
    }

    public void diminuerMagie(double quantite) {
        verifierQuantiteMagie(quantite);
        modifierMagie(-quantite);
    }

    public String getNom() {
        return nom;
    }

    public Sexe getSexe() {
        return sexe;
    }

    public Race getRace() {
        return race;
    }

    public int getAge() {
        return age;
    }

    public int getNiveauFaim() {
        return niveauFaim;
    }

    public boolean aFaim() {
        return niveauFaim > VALEUR_MINIMALE;
    }

    public boolean estAuRepos() {
        return auRepos;
    }

    public double getMagieDeNoel() {
        return magieDeNoel;
    }

    private void modifierMagie(double quantite) {
        guardAgainstInfiniteDouble(quantite);
        magieDeNoel = Math.max(
                VALEUR_MINIMALE,
                Math.min(VALEUR_MAXIMALE, magieDeNoel + quantite));
    }

    private void guardAgainstInfiniteDouble(double value) throws IllegalArgumentException {
         if (!Double.isFinite(quantite)) {
            throw new IllegalArgumentException("La quantité de magie doit être finie.");
        }
    } 

    private static void verifierQuantiteMagie(double quantite) {
        if (!Double.isFinite(quantite) || quantite < 0) {
            throw new IllegalArgumentException("La quantité de magie doit être positive et finie.");
        }
    }

    private static void verifierPourcentage(int valeur, String nomValeur) {
        if (valeur < VALEUR_MINIMALE || valeur > VALEUR_MAXIMALE) {
            throw new IllegalArgumentException(nomValeur + " doit être compris entre 0 et 100.");
        }
    }

    private static void verifierMagie(double valeur) {
        if (!Double.isFinite(valeur)
                || valeur < VALEUR_MINIMALE
                || valeur > VALEUR_MAXIMALE) {
            throw new IllegalArgumentException("La magie de Noël doit être comprise entre 0 et 100.");
        }
    }
}
