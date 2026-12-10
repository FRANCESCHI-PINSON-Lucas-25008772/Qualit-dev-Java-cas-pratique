package fr.amu.iut.santavillage.view.console;

import fr.amu.iut.santavillage.command.Command;
import fr.amu.iut.santavillage.command.CommandHistory;
import fr.amu.iut.santavillage.command.ExamineCommand;
import fr.amu.iut.santavillage.command.MaintainCommand;
import fr.amu.iut.santavillage.command.RankingCommand;
import fr.amu.iut.santavillage.command.ShowColonyCommand;
import fr.amu.iut.santavillage.command.ShowVillageCommand;
import fr.amu.iut.santavillage.command.TransferCommand;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Santa;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.simulation.EventLog;
import fr.amu.iut.santavillage.simulation.Simulation;
import fr.amu.iut.santavillage.simulation.TurnReport;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Console game: the user drives Santa with a menu, then ends the turn to let one hour pass.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class ConsoleApp {

    private static final String MENU = """

            What should Santa do?
              1. Show the village
              2. Examine a building (free)
              3. Maintain a building (1 action)
              4. Transfer a character (1 action)
              5. Show the werewolf colony
              6. Rank the characters by magic
              7. Show Santa's last actions
              8. Show the last events
              9. End the turn
              0. Quit""";

    private final Simulation simulation;
    private final ConsoleIO io;
    private final Village village;
    private final Santa santa;
    private final CommandHistory history = new CommandHistory();
    private final EventLog log = new EventLog();

    /**
     * Creates the console game.
     *
     * @param simulation the simulation to play, not {@code null}
     * @param io         the console, not {@code null}
     */
    public ConsoleApp(Simulation simulation, ConsoleIO io) {
        this.simulation = Objects.requireNonNull(simulation, "The simulation is mandatory.");
        this.io = Objects.requireNonNull(io, "The console is mandatory.");
        this.village = simulation.getVillage();
        this.santa = village.getSanta();
        simulation.addListener(log);
        simulation.addListener(this::print);
    }

    /** Plays until the game is won or lost, or the user quits. */
    public void run() {
        io.println("Reach " + simulation.getWinThreshold() + " Christmas magic to start Santa's round,"
                + " but do not fall under " + simulation.getLoseThreshold() + ".");
        boolean playing = true;
        while (playing && !simulation.getState().isOver()) {
            io.println(status());
            io.println(MENU);
            Optional<Integer> choice = io.readInt("Your choice", 0, 9);
            playing = choice.isPresent() && handle(choice.get());
        }
        io.println(simulation.getState().isOver() ? simulation.getState().getMessage() : "Goodbye!");
    }

    private String status() {
        return String.format("%n[Turn %d - %s] magic %d (lose < %d, win >= %d) - Santa has %d action(s) left",
                simulation.getTurn(), village.getClockTower().showTime(), village.countMagic(),
                simulation.getLoseThreshold(), simulation.getWinThreshold(), santa.getRemainingActions());
    }

    /**
     * Does what the user chose.
     *
     * @param choice the number of the menu entry
     * @return {@code false} to quit
     */
    private boolean handle(int choice) {
        switch (choice) {
            case 1 -> execute(new ShowVillageCommand(village));
            case 2 -> chooseBuilding("Which building?", village.getBuildings())
                    .ifPresent(building -> execute(new ExamineCommand(santa, building)));
            case 3 -> chooseBuilding("Which building? (it must be dirty and empty)", village.getBuildings())
                    .ifPresent(building -> execute(new MaintainCommand(santa, building)));
            case 4 -> transfer();
            case 5 -> execute(new ShowColonyCommand(simulation.getColony()));
            case 6 -> execute(new RankingCommand(village));
            case 7 -> history.forEach(line -> io.println(" - " + line));
            case 8 -> log.forEach(io::println);
            case 9 -> simulation.nextTurn();
            case 0 -> {
                return false;
            }
            default -> throw new IllegalArgumentException("Unknown choice " + choice);
        }
        return true;
    }

    private void transfer() {
        Optional<Character> character = io.choose("Which character?", village.getAllCharacters(),
                Character::describe);
        if (character.isEmpty()) {
            return;
        }
        Building from = village.findBuildingOf(character.get()).orElseThrow();
        List<Building> destinations = village.getBuildings().stream()
                .filter(building -> building != from && building.accepts(character.get())).toList();
        chooseBuilding("Where to?", destinations)
                .ifPresent(to -> execute(new TransferCommand(santa, character.get(), from, to)));
    }

    private Optional<Building> chooseBuilding(String title, List<Building> buildings) {
        return io.choose(title, buildings, building -> String.format("%-16s %-12s %2d/%-2d %s",
                building.getName(), building.getClass().getSimpleName(), building.getNumberOfCharacters(),
                building.getCapacity(), building.getCleanliness()));
    }

    private void execute(Command command) {
        try {
            io.println(history.execute(command));
        } catch (VillageException e) {
            io.println("Impossible: " + e.getMessage());
        }
    }

    private void print(TurnReport report) {
        io.println("\n=== Turn " + report.turn() + " - " + report.time() + " ===");
        report.events().forEach(event -> io.println(" * " + event));
        io.println("Total magic: " + report.magic());
    }
}
