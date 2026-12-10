package fr.amu.iut.santavillage.simulation;

/**
 * State of the game after a turn.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum GameState {
    /** The game goes on. */
    RUNNING("The simulation goes on."),
    /** The village has enough magic: Santa starts his round. */
    WON("The village is full of Christmas magic: Santa starts his round. You win!"),
    /** The village has too little magic left (or nobody left). */
    LOST("Christmas magic has faded away from the village. You lose.");

    private final String message;

    GameState(String message) {
        this.message = message;
    }

    /**
     * Gives the message shown to the user for this state.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Tells whether the game is over.
     *
     * @return {@code true} if won or lost
     */
    public boolean isOver() {
        return this != RUNNING;
    }
}
