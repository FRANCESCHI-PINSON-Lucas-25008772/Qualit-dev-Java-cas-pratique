package fr.amu.iut.santavillage.model.werewolf.howl;

import fr.amu.iut.santavillage.model.character.Werewolf;

/**
 * Howl expressing the belonging to a pack. The members of the pack answer it once; an answer is not answered.
 *
 * @param emitter  the werewolf that howls
 * @param response {@code true} if this howl answers another belonging howl
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public record BelongingHowl(Werewolf emitter, boolean response) implements Howl {

    @Override
    public String describe() {
        String pack = emitter.getPack() == null ? "nobody" : emitter.getPack().getName();
        return emitter.getName() + (response ? " answers: " : " howls: ") + "we are " + pack + "!";
    }
}
