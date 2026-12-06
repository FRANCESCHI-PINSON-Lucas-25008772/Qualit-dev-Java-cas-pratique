package fr.amu.iut.santavillage.model.werewolf;

/**
 * Domination rank in a pack, a lower-case Greek letter: alpha dominates beta, which dominates gamma,
 * and so on. Omega is always the last: the scapegoats of the pack.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public enum GreekRank {
    /** Alpha. */ ALPHA('α'),
    /** Beta. */ BETA('β'),
    /** Gamma. */ GAMMA('γ'),
    /** Delta. */ DELTA('δ'),
    /** Epsilon. */ EPSILON('ε'),
    /** Zeta. */ ZETA('ζ'),
    /** Eta. */ ETA('η'),
    /** Theta. */ THETA('θ'),
    /** Iota. */ IOTA('ι'),
    /** Kappa. */ KAPPA('κ'),
    /** Lambda. */ LAMBDA('λ'),
    /** Mu. */ MU('μ'),
    /** Nu. */ NU('ν'),
    /** Xi. */ XI('ξ'),
    /** Omicron. */ OMICRON('ο'),
    /** Pi. */ PI('π'),
    /** Rho. */ RHO('ρ'),
    /** Sigma. */ SIGMA('σ'),
    /** Tau. */ TAU('τ'),
    /** Upsilon. */ UPSILON('υ'),
    /** Phi. */ PHI('φ'),
    /** Chi. */ CHI('χ'),
    /** Psi. */ PSI('ψ'),
    /** Omega: the scapegoats. */ OMEGA('ω');

    private final char symbol;

    GreekRank(char symbol) {
        this.symbol = symbol;
    }

    /**
     * Gives the Greek letter.
     *
     * @return the symbol, for example 'α'
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Gives the rank just below, but never omega (omega is given on purpose, not by going down).
     *
     * @return the next letter, PSI staying PSI and OMEGA staying OMEGA
     */
    public GreekRank next() {
        if (this == PSI || this == OMEGA) {
            return this;
        }
        return values()[ordinal() + 1];
    }

    /**
     * Tells whether this rank dominates another one.
     *
     * @param other the other rank
     * @return {@code true} if this letter comes before the other one
     */
    public boolean dominates(GreekRank other) {
        return ordinal() < other.ordinal();
    }
}
