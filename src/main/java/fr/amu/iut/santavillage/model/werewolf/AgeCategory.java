package fr.amu.iut.santavillage.model.werewolf;

/**
 * Age category of a werewolf, with the weight of the strength in its level.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum AgeCategory {
    /** Young: its strength counts for 60 % of its level. */
    YOUNG(60),
    /** Adult: its strength counts fully. */
    ADULT(100),
    /** Old: its strength counts for 80 %. */
    OLD(80);

    private final int levelPercent;

    AgeCategory(int levelPercent) {
        this.levelPercent = levelPercent;
    }

    /**
     * Gives how much the strength counts in the level, in percent.
     *
     * @return the percentage
     */
    public int getLevelPercent() {
        return levelPercent;
    }

    /**
     * Gives the next category when growing older.
     *
     * @return YOUNG becomes ADULT, ADULT and OLD become OLD
     */
    public AgeCategory next() {
        return this == YOUNG ? ADULT : OLD;
    }
}
