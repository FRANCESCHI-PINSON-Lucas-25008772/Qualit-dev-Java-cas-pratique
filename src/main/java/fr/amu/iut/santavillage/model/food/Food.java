package fr.amu.iut.santavillage.model.food;
public enum Nourriture {
    BISCUIT(10),
    CHOCOLAT_CHAUD(15),
    GUIMAUVE(5),
    GRUAU_D_AVOINE(20),
    SUCRE_D_ORGE(8),
    BONBON(6);

    private final int apportNutritif;

    Nourriture(int apportNutritif) {
        this.apportNutritif = apportNutritif;
    }

    public int getApportNutritif() {
        return apportNutritif;
    }
}
