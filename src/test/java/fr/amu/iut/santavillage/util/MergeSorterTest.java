package fr.amu.iut.santavillage.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests of the hand-written merge sort.
 */
class MergeSorterTest {

    @Test
    @DisplayName("Une liste vide ou d'un élément reste identique")
    void emptyOrSingle_unchanged() {
        assertEquals(List.of(), MergeSorter.sort(List.<Integer>of(), Comparator.naturalOrder()));
        assertEquals(List.of(7), MergeSorter.sort(List.of(7), Comparator.naturalOrder()));
    }

    @Test
    @DisplayName("Une liste à l'envers est triée, sans modifier la liste d'origine")
    void reversed_isSorted_inputUnchanged() {
        List<Integer> input = List.of(5, 4, 3, 2, 1);
        assertEquals(List.of(1, 2, 3, 4, 5), MergeSorter.sort(input, Comparator.naturalOrder()));
        assertEquals(List.of(5, 4, 3, 2, 1), input);
    }

    @Test
    @DisplayName("Le tri est stable : deux éléments égaux gardent leur ordre")
    void sort_isStable() {
        List<String> words = List.of("bb", "a", "cc", "d", "ee");
        assertEquals(List.of("a", "d", "bb", "cc", "ee"), MergeSorter.sort(words, Comparator.comparingInt(String::length)));
    }

    @Test
    @DisplayName("1000 nombres aléatoires sont triés comme avec List.sort")
    void randomNumbers_sameAsListSort() {
        Random random = new Random(42);
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            numbers.add(random.nextInt(100));
        }
        List<Integer> expected = new ArrayList<>(numbers);
        expected.sort(Comparator.reverseOrder());
        assertEquals(expected, MergeSorter.sort(numbers, Comparator.reverseOrder()));
    }
}
