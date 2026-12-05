package fr.amu.iut.santavillage.model.food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Tests of the food types.
 */
class FoodTest {

    @ParameterizedTest
    @EnumSource(Food.class)
    @DisplayName("Chaque nourriture a une valeur nutritive positive")
    void eachFood_hasPositiveValue(Food food) {
        assertTrue(food.getNutritionalValue() > 0);
    }

    @Test
    @DisplayName("Les friandises sont le sucre d'orge et les bonbons")
    void treats_areBarleySugarAndCandy() {
        EnumSet<Food> treats = EnumSet.noneOf(Food.class);
        for (Food food : Food.values()) {
            if (food.isTreat()) {
                treats.add(food);
            }
        }
        assertEquals(EnumSet.of(Food.BARLEY_SUGAR, Food.CANDY), treats);
    }
}
