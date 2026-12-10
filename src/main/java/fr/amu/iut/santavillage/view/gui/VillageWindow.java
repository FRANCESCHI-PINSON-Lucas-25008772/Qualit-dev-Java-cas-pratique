package fr.amu.iut.santavillage.view.gui;

import fr.amu.iut.santavillage.command.Command;
import fr.amu.iut.santavillage.command.CommandHistory;
import fr.amu.iut.santavillage.command.ExamineCommand;
import fr.amu.iut.santavillage.command.MaintainCommand;
import fr.amu.iut.santavillage.command.RankingCommand;
import fr.amu.iut.santavillage.command.ShowColonyCommand;
import fr.amu.iut.santavillage.command.TransferCommand;
import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Santa;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.simulation.GameState;
import fr.amu.iut.santavillage.simulation.Simulation;
import fr.amu.iut.santavillage.simulation.SimulationListener;
import fr.amu.iut.santavillage.simulation.TurnReport;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Objects;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;

/**
 * Main window of the graphical interface.
 * <p>
 * On the left, the buildings; in the middle, the selected building as Santa examines it, and its
 * characters; on the right, the log of the events. At the bottom, Santa's actions and the progress of
 * the Christmas magic between the losing and the winning thresholds. The "Auto" button lets the hours
 * pass by themselves, every second, with a Swing {@link Timer}.
 * <p>
 * The window only talks to the model through commands, and listens to the simulation (Observer): the
 * notifications are passed to the Swing thread with {@link SwingUtilities#invokeLater(Runnable)}.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class VillageWindow extends JFrame implements SimulationListener {

    private static final long serialVersionUID = 1L;
    /** Delay between two turns in automatic mode, in milliseconds. */
    public static final int AUTO_DELAY = 1000;

    private final transient Simulation simulation;
    private final transient Village village;
    private final transient Santa santa;
    private final transient CommandHistory history = new CommandHistory();

    private final DefaultListModel<Building> buildingModel = new DefaultListModel<>();
    private final JList<Building> buildingList = new JList<>(buildingModel);
    private final DefaultListModel<Character> characterModel = new DefaultListModel<>();
    private final JList<Character> characterList = new JList<>(characterModel);
    private final JTextArea details = new JTextArea();
    private final JTextArea log = new JTextArea();
    private final JComboBox<Building> destinations = new JComboBox<>();
    private final JLabel status = new JLabel();
    private final JProgressBar magicBar = new JProgressBar();
    private final JButton endTurn = new JButton("End the turn");
    private final JToggleButton auto = new JToggleButton("Auto");
    private final Timer timer;

    /**
     * Creates the window, not visible yet.
     *
     * @param simulation the simulation to play, not {@code null}
     */
    public VillageWindow(Simulation simulation) {
        super("Santa Village Simulator");
        this.simulation = Objects.requireNonNull(simulation, "The simulation is mandatory.");
        this.village = simulation.getVillage();
        this.santa = village.getSanta();
        this.timer = new Timer(AUTO_DELAY, event -> playTurn());
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        buildLayout();
        simulation.addListener(this);
        refresh();
        setPreferredSize(new Dimension(1200, 720));
        pack();
        setLocationRelativeTo(null);
    }

    private void buildLayout() {
        Font mono = new Font(Font.MONOSPACED, Font.PLAIN, 12);
        details.setEditable(false);
        details.setFont(mono);
        log.setEditable(false);
        log.setFont(mono);
        buildingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        buildingList.setCellRenderer(new LabelRenderer<Building>(building -> String.format("%s  %d/%d  %s",
                building.getName(), building.getNumberOfCharacters(), building.getCapacity(),
                building.getCleanliness())));
        buildingList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedBuilding();
            }
        });
        characterList.setCellRenderer(new LabelRenderer<Character>(Character::describe));
        characterList.addListSelectionListener(event -> updateDestinations());
        destinations.setRenderer(new LabelRenderer<Building>(Building::getName));

        JPanel middle = new JPanel(new GridLayout(2, 1));
        middle.add(titled(new JScrollPane(details), "Examined building"));
        middle.add(titled(new JScrollPane(characterList), "Characters"));
        JSplitPane right = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, middle,
                titled(new JScrollPane(log), "Events"));
        right.setResizeWeight(0.55);
        JSplitPane main = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                titled(new JScrollPane(buildingList), "Buildings"), right);
        main.setDividerLocation(280);

        JButton maintain = new JButton("Maintain (1 action)");
        maintain.addActionListener(event -> selectedBuilding()
                .ifPresent(building -> execute(new MaintainCommand(santa, building))));
        JButton transfer = new JButton("Transfer to (1 action)");
        transfer.addActionListener(event -> transfer());
        JButton colony = new JButton("Werewolf colony");
        colony.addActionListener(event -> showText("Werewolf colony", new ShowColonyCommand(simulation.getColony())));
        JButton ranking = new JButton("Magic ranking");
        ranking.addActionListener(event -> showText("Magic ranking", new RankingCommand(village)));
        endTurn.addActionListener(event -> playTurn());
        auto.addActionListener(event -> {
            if (auto.isSelected()) {
                timer.start();
            } else {
                timer.stop();
            }
        });

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(maintain);
        actions.add(transfer);
        actions.add(destinations);
        actions.add(colony);
        actions.add(ranking);
        actions.add(endTurn);
        actions.add(auto);
        magicBar.setStringPainted(true);
        magicBar.setMinimum(simulation.getLoseThreshold());
        magicBar.setMaximum(simulation.getWinThreshold());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(status, BorderLayout.WEST);
        bottom.add(magicBar, BorderLayout.CENTER);
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        getContentPane().add(main, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
    }

    private static JScrollPane titled(JScrollPane pane, String title) {
        pane.setBorder(BorderFactory.createTitledBorder(title));
        return pane;
    }

    /** Plays one turn, unless the game is over. */
    void playTurn() {
        if (!simulation.getState().isOver()) {
            simulation.nextTurn();
        }
    }

    private void transfer() {
        Character character = characterList.getSelectedValue();
        Building to = (Building) destinations.getSelectedItem();
        if (character == null || to == null) {
            message("Select a character, then a destination.");
            return;
        }
        village.findBuildingOf(character)
                .ifPresent(from -> execute(new TransferCommand(santa, character, from, to)));
    }

    private void execute(Command command) {
        try {
            append(history.execute(command));
        } catch (VillageException e) {
            message(e.getMessage());
        }
        refresh();
    }

    private void showText(String title, Command command) {
        try {
            JTextArea text = new JTextArea(command.execute(), 25, 80);
            text.setEditable(false);
            text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(text), title, JOptionPane.PLAIN_MESSAGE);
        } catch (VillageException e) {
            message(e.getMessage());
        }
    }

    private void message(String text) {
        if (isShowing()) {
            JOptionPane.showMessageDialog(this, text, "Impossible", JOptionPane.WARNING_MESSAGE);
        } else {
            append("Impossible: " + text);
        }
    }

    private Optional<Building> selectedBuilding() {
        return Optional.ofNullable(buildingList.getSelectedValue());
    }

    private void showSelectedBuilding() {
        characterModel.clear();
        selectedBuilding().ifPresentOrElse(building -> {
            details.setText(new ExamineCommand(santa, building).execute());
            building.getCharacters().forEach(characterModel::addElement);
        }, () -> details.setText("Select a building."));
        updateDestinations();
    }

    private void updateDestinations() {
        destinations.removeAllItems();
        Character character = characterList.getSelectedValue();
        if (character == null) {
            return;
        }
        Building from = village.findBuildingOf(character).orElse(null);
        for (Building building : village.getBuildings()) {
            if (building != from && building.accepts(character) && !building.isFull()) {
                destinations.addItem(building);
            }
        }
    }

    /** Updates every part of the window from the model. */
    void refresh() {
        Building selected = buildingList.getSelectedValue();
        buildingModel.clear();
        village.getBuildings().forEach(buildingModel::addElement);
        if (selected != null) {
            buildingList.setSelectedValue(selected, true);
        }
        showSelectedBuilding();
        int magic = village.countMagic();
        magicBar.setValue(magic);
        magicBar.setString("Christmas magic " + magic + " / " + simulation.getWinThreshold());
        status.setText(String.format("Turn %d - %s - %d action(s) left   ", simulation.getTurn(),
                village.getClockTower().showTime(), santa.getRemainingActions()));
        endTurn.setEnabled(!simulation.getState().isOver());
    }

    private void append(String line) {
        log.append(line + "\n");
        log.setCaretPosition(log.getDocument().getLength());
    }

    /**
     * Shows the events of the turn and updates the window, on the Swing thread.
     *
     * @param report what happened during the turn
     */
    @Override
    public void turnPlayed(TurnReport report) {
        SwingUtilities.invokeLater(() -> {
            append("--- Turn " + report.turn() + " (" + report.time() + ") magic " + report.magic() + " ---");
            report.events().forEach(this::append);
            refresh();
        });
    }

    /**
     * Stops the automatic mode and announces the end of the game, on the Swing thread.
     *
     * @param state the final state
     */
    @Override
    public void gameOver(GameState state) {
        SwingUtilities.invokeLater(() -> {
            timer.stop();
            auto.setSelected(false);
            append(state.getMessage());
            if (isShowing()) {
                JOptionPane.showMessageDialog(this, state.getMessage(), "End of the game",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
    }

    /** Stops the automatic mode and releases the window. */
    @Override
    public void dispose() {
        timer.stop();
        simulation.removeListener(this);
        super.dispose();
    }

    /**
     * Gives the text of the event log, for the tests.
     *
     * @return the log
     */
    String getLogText() {
        return log.getText();
    }

    /**
     * Gives the text of the status line, for the tests.
     *
     * @return the status
     */
    String getStatusText() {
        return status.getText();
    }

    /**
     * Gives the list of the buildings, for the tests.
     *
     * @return the list
     */
    JList<Building> getBuildingList() {
        return buildingList;
    }
}
