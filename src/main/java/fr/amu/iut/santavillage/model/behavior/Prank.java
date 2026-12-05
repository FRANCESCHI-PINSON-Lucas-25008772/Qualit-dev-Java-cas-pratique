package fr.amu.iut.santavillage.model.behavior;

/**
 * Pranks a prankster elf can play. Pranks are unlimited and never stored.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum Prank {
    /** Milk that changes colour. */
    MAGIC_MILK("magic milk"),
    /** Soup poured into a stocking. */
    SOUP_IN_STOCKING("soup in a stocking"),
    /** Everything wrapped in toilet paper. */
    TOILET_PAPER("rolled toilet paper"),
    /** Googly eyes stuck everywhere. */
    GOOGLY_EYES("googly eyes"),
    /** A zip line across the room. */
    ZIP_LINE("zip line");

    private final String label;

    Prank(String label) {
        this.label = label;
    }

    /**
     * Gives the name of the prank, for display.
     *
     * @return the label
     */
    public String getLabel() {
        return label;
    }
}
