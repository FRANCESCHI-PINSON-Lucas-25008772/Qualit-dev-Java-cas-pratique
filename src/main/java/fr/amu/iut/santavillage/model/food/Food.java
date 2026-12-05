package fr.amu.iut.santavillage.model.food;

/**
 * Food the characters can eat, each with its own nutritional value.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum Food {
    /** Cookie. */
    COOKIE(10, false),
    /** Hot chocolate. */
    HOT_CHOCOLATE(15, false),
    /** Marshmallow. */
    MARSHMALLOW(5, false),
    /** Oatmeal. */
    OATMEAL(20, false),
    /** Barley sugar (a treat). */
    BARLEY_SUGAR(8, true),
    /** Candy (a treat). */
    CANDY(6, true);

    private final int nutritionalValue;
    private final boolean treat;

    Food(int nutritionalValue, boolean treat) {
        this.nutritionalValue = nutritionalValue;
        this.treat = treat;
    }

    /**
     * Gives how much hunger this food removes.
     *
     * @return the nutritional value
     */
    public int getNutritionalValue() {
        return nutritionalValue;
    }

    /**
     * Tells whether this food is a treat (barley sugar or candy).
     *
     * @return {@code true} for a treat
     */
    public boolean isTreat() {
        return treat;
    }
}
