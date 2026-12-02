package fr.amu.iut.santavillage.model.food;
public enum Food {
    COOKIE(10),
    HOT_CHOCOLATE(15),
    MARSHMALLOW(5),
    OATMEAL(20),
    BARLEY_SUGAR(8),
    CANDY(6);

    private final int nutritionalIntake;

    Food(int nutritionalIntake) {
        this.nutritionalIntake = nutritionalIntake;
    }

    public int getNutritionalIntake() {
        return nutritionalIntake;
    }
}
