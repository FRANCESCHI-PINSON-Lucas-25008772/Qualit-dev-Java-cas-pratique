package fr.amu.iut.santavillage.command;

import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.village.Village;
import fr.amu.iut.santavillage.util.MergeSorter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Lists the characters of the village from the one with the most magic to the one with the least, with the
 * merge sort of the application. Free.
 *
 * @author Ombeline Chaud
 * @version 1.0
 */
public final class RankingCommand implements Command {

    /** Orders the characters by decreasing magic, then by name. */
    public static final Comparator<Character> BY_MAGIC = Comparator.comparingInt(Character::effectiveMagic)
            .reversed().thenComparing(Character::getName);

    private final Village village;

    /**
     * Creates the command.
     *
     * @param village the village, not {@code null}
     */
    public RankingCommand(Village village) {
        this.village = Objects.requireNonNull(village, "The village is mandatory.");
    }

    @Override
    public String execute() {
        List<Character> ranking = MergeSorter.sort(village.getAllCharacters(), BY_MAGIC);
        StringBuilder text = new StringBuilder();
        int position = 1;
        for (Character character : ranking) {
            text.append(String.format("%2d. %-22s magic %3d%n", position++, character.getName(),
                    character.effectiveMagic()));
        }
        return text.toString();
    }

    @Override
    public String describe() {
        return "Rank the characters by magic";
    }
}
