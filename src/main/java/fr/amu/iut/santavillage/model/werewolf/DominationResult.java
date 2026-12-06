package fr.amu.iut.santavillage.model.werewolf;

/**
 * Result of a domination attempt.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum DominationResult {
    /** The attempt was not made (target too strong, alpha female, rank not above...). */
    NOT_ATTEMPTED,
    /** The attacker dominated its target. */
    SUCCESS,
    /** The target was aggressive and the attacker failed. */
    FAILURE
}
