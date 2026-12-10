package fr.amu.iut.santavillage.model.werewolf.howl;

import fr.amu.iut.santavillage.model.character.Werewolf;

/**
 * Howl of a werewolf showing aggressiveness,
 * in answer to a domination attempt or towards an omega.
 *
 * @param emitter the aggressive werewolf
 * @param target  the werewolf it threatens
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public record AggressivenessHowl(Werewolf emitter, Werewolf target) implements Howl {

    @Override
    public String describe() {
        return emitter.getName() + " growls aggressively at " + target.getName() + ".";
    }
}
