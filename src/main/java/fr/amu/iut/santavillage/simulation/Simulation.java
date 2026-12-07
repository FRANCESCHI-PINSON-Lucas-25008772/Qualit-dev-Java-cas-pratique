package fr.amu.iut.santavillage.simulation;

import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.model.werewolf.Colony;
import fr.amu.iut.santavillage.simulation.event.DirtEvent;
import fr.amu.iut.santavillage.simulation.event.FuneralEncounterEvent;
import fr.amu.iut.santavillage.simulation.event.MagicDecayEvent;
import fr.amu.iut.santavillage.simulation.event.NeedsEvent;
import fr.amu.iut.santavillage.simulation.event.PrankEvent;
import fr.amu.iut.santavillage.simulation.event.RestockEvent;
import fr.amu.iut.santavillage.simulation.event.SoundEvent;
import fr.amu.iut.santavillage.simulation.event.VillageEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.random.RandomGenerator;

/**
 * The temporal side of the village: each call to {@link #nextTurn()} makes one hour pass.
 * <p>
 * A turn resets what only lasts one turn, applies the random events, makes every character do the
 * activity of its building, makes the werewolf colony live, advances the clock tower, then checks the
 * total magic: above the winning threshold Santa starts his round, under the losing threshold the game
 * is lost. Finally Santa gets his actions back, and the user can play.
 * <p>
 * The activities of the buildings run in parallel on an {@link ActivityRunner}: close the simulation to
 * stop its threads.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public class Simulation implements AutoCloseable {

    private final Village village;
    private final Colony colony;
    private final RandomGenerator random;
    private final List<VillageEvent> events;
    private final int winThreshold;
    private final int loseThreshold;
    private final ActivityRunner runner = new ActivityRunner();
    private final List<SimulationListener> listeners = new CopyOnWriteArrayList<>();
    private int turn;
    private GameState state = GameState.RUNNING;

    /**
     * Creates a simulation.
     *
     * @param village       the village, not {@code null}
     * @param colony        the werewolf colony of the village, not {@code null}
     * @param random        the source of randomness, not {@code null}
     * @param events        the random events applied at each turn, in order
     * @param winThreshold  the total magic from which the game is won
     * @param loseThreshold the total magic under which the game is lost
     * @throws IllegalArgumentException if the losing threshold is not under the winning one
     */
    public Simulation(Village village, Colony colony, RandomGenerator random, List<? extends VillageEvent> events,
            int winThreshold, int loseThreshold) {
        if (loseThreshold >= winThreshold) {
            throw new IllegalArgumentException("The losing threshold must be under the winning threshold.");
        }
        this.village = Objects.requireNonNull(village, "The village is mandatory.");
        this.colony = Objects.requireNonNull(colony, "The colony is mandatory.");
        this.random = Objects.requireNonNull(random, "The random generator is mandatory.");
        this.events = List.copyOf(events);
        this.winThreshold = winThreshold;
        this.loseThreshold = loseThreshold;
    }

    /**
     * Gives the default random events, with the probabilities of the normal difficulty.
     *
     * @return a new list of events
     */
    public static List<VillageEvent> defaultEvents() {
        return defaultEvents(Difficulty.NORMAL);
    }

    /**
     * Gives the default random events, balanced for a difficulty.
     *
     * @param difficulty the difficulty, not {@code null}
     * @return a new list of events
     */
    public static List<VillageEvent> defaultEvents(Difficulty difficulty) {
        double factor = difficulty.getEventFactor();
        return List.of(new NeedsEvent(Math.min(1, 0.3 * factor)), new DirtEvent(Math.min(1, 0.03 * factor)),
                new RestockEvent(Math.min(1, 0.3 / factor)), new SoundEvent(0.15), new PrankEvent(0.05),
                new FuneralEncounterEvent(Math.min(1, 0.015 * factor)),
                new MagicDecayEvent(difficulty.getMagicDecay()));
    }

    /**
     * Plays one turn.
     *
     * @return what happened
     * @throws IllegalStateException if the game is already over
     */
    public TurnReport nextTurn() {
        if (state.isOver()) {
            throw new IllegalStateException("The game is over.");
        }
        turn++;
        for (Character character : village.getAllCharacters()) {
            character.newTurn();
        }
        List<String> happened = new ArrayList<>();
        for (VillageEvent event : events) {
            happened.addAll(event.happen(village, random));
        }
        happened.addAll(runActivities(village.getBuildings()));
        happened.addAll(colony.tick(village.getBuildings(), random));
        village.getClockTower().advanceOneHour();
        int magic = village.countMagic();
        state = evaluate(magic);
        village.getSanta().beginTurn();
        TurnReport report = new TurnReport(turn, village.getClockTower().showTime(), magic, happened, state);
        for (SimulationListener listener : listeners) {
            listener.turnPlayed(report);
            if (state.isOver()) {
                listener.gameOver(state);
            }
        }
        return report;
    }

    /**
     * Subscribes a listener, told about every turn (Observer design pattern).
     *
     * @param listener the listener, not {@code null}
     */
    public void addListener(SimulationListener listener) {
        listeners.add(Objects.requireNonNull(listener, "The listener is mandatory."));
    }

    /**
     * Unsubscribes a listener.
     *
     * @param listener the listener
     */
    public void removeListener(SimulationListener listener) {
        listeners.remove(listener);
    }

    /**
     * Makes every building run its activities for one turn, in parallel.
     *
     * @param buildings the buildings of the village
     * @return what happened
     */
    protected List<String> runActivities(List<Building> buildings) {
        return runner.run(buildings);
    }

    /** Stops the threads used by the simulation. */
    @Override
    public void close() {
        runner.close();
    }

    private GameState evaluate(int magic) {
        if (village.countCharacters() == 0 || magic < loseThreshold) {
            return GameState.LOST;
        }
        return magic >= winThreshold ? GameState.WON : GameState.RUNNING;
    }

    /**
     * Gives the village.
     *
     * @return the village
     */
    public Village getVillage() {
        return village;
    }

    /**
     * Gives the werewolf colony.
     *
     * @return the colony
     */
    public Colony getColony() {
        return colony;
    }

    /**
     * Gives the number of turns played.
     *
     * @return the number of the last turn, 0 before the first one
     */
    public int getTurn() {
        return turn;
    }

    /**
     * Gives the state of the game.
     *
     * @return the state after the last turn
     */
    public GameState getState() {
        return state;
    }

    /**
     * Gives the total magic from which the game is won.
     *
     * @return the winning threshold
     */
    public int getWinThreshold() {
        return winThreshold;
    }

    /**
     * Gives the total magic under which the game is lost.
     *
     * @return the losing threshold
     */
    public int getLoseThreshold() {
        return loseThreshold;
    }
}
