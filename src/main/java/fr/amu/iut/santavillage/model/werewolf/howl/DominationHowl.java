package fr.amu.iut.santavillage.model.werewolf.howl;

import fr.amu.iut.santavillage.model.character.Werewolf;

/**
 * Howl of a werewolf trying to dominate another one.
 *
 * @param emitter the werewolf trying to dominate
 * @param target  the werewolf it wants to dominate
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public record DominationHowl(Werewolf emitter, Werewolf target) implements Howl {

    @Override
    public String describe() {
        return emitter.getName() + " howls its domination over " + target.getName() + ".";
    }
}
