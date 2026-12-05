package fr.amu.iut.santavillage.model.building;

import fr.amu.iut.santavillage.model.character.Character;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Clock tower: unique in the village, cannot host any character, counts the total Christmas magic of
 * the village and gives the (simulated) time.
 * <p>
 * The simulation starts on December 1st at 08:00 and each turn lasts one hour.
 *
 * @author Ombeline Chaud, Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class ClockTower extends NonOccupiableBuilding {

    /** Surface of the clock tower. */
    public static final int SURFACE = 20;
    /** Date and time when the simulation starts. */
    public static final LocalDateTime START = LocalDateTime.of(2026, 12, 1, 8, 0);

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", Locale.ENGLISH);

    private LocalDateTime time;
    private int totalMagic;

    /** Creates the clock tower, showing the start time. */
    public ClockTower() {
        super("Clock tower", SURFACE);
        this.time = START;
    }

    /**
     * Counts the total Christmas magic of all the characters in the given buildings, and keeps it.
     * <p>
     * The magic of each character is its {@link Character#effectiveMagic()}, so a visiting child counts
     * double. The wildcard {@code ? extends Building} accepts a list of any kind of building.
     *
     * @param buildings the buildings of the village
     * @return the total magic
     */
    public int countMagic(List<? extends Building> buildings) {
        int total = 0;
        for (Building building : buildings) {
            for (Character character : building.getCharacters()) {
                total += character.effectiveMagic();
            }
        }
        totalMagic = total;
        return total;
    }

    /** Moves the clock forward by one hour (one turn). */
    public void advanceOneHour() {
        time = time.plusHours(1);
    }

    /**
     * Gives the last total counted by {@link #countMagic(List)}.
     *
     * @return the total magic of the village
     */
    public int getTotalMagic() {
        return totalMagic;
    }

    /**
     * Gives the simulated date and time.
     *
     * @return the current time
     */
    public LocalDateTime getTime() {
        return time;
    }

    /**
     * Gives the simulated time, ready to display.
     *
     * @return for example "Tue 1 Dec, 08:00"
     */
    public String showTime() {
        return time.format(FORMAT);
    }

    @Override
    public String showBuilding() {
        return super.showBuilding() + "\n time: " + showTime() + "\n total magic: " + totalMagic;
    }
}
