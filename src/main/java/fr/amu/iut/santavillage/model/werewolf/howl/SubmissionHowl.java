package fr.amu.iut.santavillage.model.werewolf.howl;

import fr.amu.iut.santavillage.model.character.Werewolf;

/**
 * Howl of a werewolf accepting to submit, in answer to a domination.
 *
 * @param emitter  the werewolf that submits
 * @param dominant the werewolf that dominated it
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public record SubmissionHowl(Werewolf emitter, Werewolf dominant) implements Howl {

    @Override
    public String describe() {
        return emitter.getName() + " submits to " + dominant.getName() + ".";
    }
}
