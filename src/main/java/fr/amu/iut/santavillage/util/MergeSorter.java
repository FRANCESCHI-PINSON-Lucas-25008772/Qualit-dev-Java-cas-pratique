package fr.amu.iut.santavillage.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Merge sort, written by hand.
 * <p>
 * Principle: a list of 0 or 1 element is sorted; a longer list is cut in two halves, each half is
 * sorted (recursively), then the two sorted halves are merged by repeatedly taking the smaller head.
 * <p>
 * Complexity: O(n log n) comparisons in every case (the list is halved log n times, and each level
 * merges n elements), O(n) extra memory. The sort is stable: two equal elements keep their order.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class MergeSorter {

    private MergeSorter() {
        // Utility class: no instance.
    }

    /**
     * Sorts a list without modifying it.
     * <p>
     * Generic method: it works for any type {@code T}. The comparator may compare a supertype of
     * {@code T} ({@code ? super T}), for example a {@code Comparator<Character>} to sort werewolves.
     *
     * @param <T>        the type of the elements
     * @param list       the list to sort, not modified
     * @param comparator gives the order of the elements
     * @return a new sorted list
     */
    public static <T> List<T> sort(List<? extends T> list, Comparator<? super T> comparator) {
        List<T> copy = new ArrayList<>(list);
        sortRange(copy, 0, copy.size(), comparator);
        return copy;
    }

    // Sorts the elements from index "from" (included) to "to" (excluded).
    private static <T> void sortRange(List<T> list, int from, int to, Comparator<? super T> comparator) {
        if (to - from <= 1) {
            return;
        }
        int middle = (from + to) / 2;
        sortRange(list, from, middle, comparator);
        sortRange(list, middle, to, comparator);
        merge(list, from, middle, to, comparator);
    }

    // Merges the two sorted halves [from, middle) and [middle, to).
    private static <T> void merge(List<T> list, int from, int middle, int to, Comparator<? super T> comparator) {
        List<T> merged = new ArrayList<>(to - from);
        int left = from;
        int right = middle;
        while (left < middle && right < to) {
            // "<=" takes the left element first when equal: this keeps the sort stable
            if (comparator.compare(list.get(left), list.get(right)) <= 0) {
                merged.add(list.get(left++));
            } else {
                merged.add(list.get(right++));
            }
        }
        while (left < middle) {
            merged.add(list.get(left++));
        }
        while (right < to) {
            merged.add(list.get(right++));
        }
        for (int i = 0; i < merged.size(); i++) {
            list.set(from + i, merged.get(i));
        }
    }
}
