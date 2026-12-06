package fr.amu.iut.santavillage.model.werewolf;

import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.howl.AggressivenessHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.DominationHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.Howl;
import fr.amu.iut.santavillage.model.werewolf.howl.SubmissionHowl;
import fr.amu.iut.santavillage.util.MergeSorter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Pack of werewolves, organised in a strict hierarchy led by the alpha couple.
 * <p>
 * Ranks: the alpha couple, then for each gender the other werewolves ordered by level get beta, gamma,
 * delta... Adults much weaker than the average of the pack are declared omega (the scapegoats).
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Pack {

    /** An adult weaker than this percentage of the average strength of the pack is an omega. */
    public static final int OMEGA_STRENGTH_PERCENT = 70;
    /** Below this domination factor, a werewolf naturally loses one rank. */
    public static final int DECLINE_THRESHOLD = -2;

    private static final Comparator<Werewolf> BY_LEVEL_DESCENDING =
            Comparator.comparingInt(Werewolf::level).reversed();

    private final String name;
    private final List<Werewolf> members;
    private AlphaCouple couple;

    /**
     * Creates a pack from solitary werewolves and sets up its hierarchy.
     *
     * @param name      the name of the pack, neither {@code null} nor blank
     * @param werewolves the founders, all solitary; among them at least an adult male and an adult female
     * @throws IllegalArgumentException if a founder already has a pack, or there is no adult couple
     */
    public Pack(String name, Collection<Werewolf> werewolves) {
        Objects.requireNonNull(name, "The name is mandatory.");
        if (name.isBlank()) {
            throw new IllegalArgumentException("The name cannot be blank.");
        }
        this.name = name;
        this.members = new ArrayList<>();
        for (Werewolf werewolf : werewolves) {
            if (!werewolf.isSolitary()) {
                throw new IllegalArgumentException(werewolf.getName() + " already has a pack.");
            }
            members.add(werewolf);
        }
        if (!canHaveCouple()) {
            throw new IllegalArgumentException("A pack needs at least an adult male and an adult female.");
        }
        for (Werewolf werewolf : members) {
            werewolf.setPack(this);
        }
        createHierarchy();
    }

    /**
     * Builds a new hierarchy with the current members.
     * <p>
     * The alpha couple is the strongest adult male and the strongest adult female. For each gender,
     * the other werewolves are sorted by decreasing level with {@link MergeSorter} and get beta, gamma...
     * in that order. Then the omegas are declared.
     * <p>
     * Complexity: O(n log n) because of the sort, n being the number of members.
     *
     * @throws IllegalStateException if there is no adult male or no adult female
     */
    public void createHierarchy() {
        Werewolf male = strongestAdult(Gender.MALE);
        Werewolf female = strongestAdult(Gender.FEMALE);
        if (male == null || female == null) {
            throw new IllegalStateException(name + " has no adult couple.");
        }
        for (Werewolf werewolf : members) {
            werewolf.setRank(null);
        }
        couple = new AlphaCouple(male, female);
        male.setRank(GreekRank.ALPHA);
        female.setRank(GreekRank.ALPHA);
        for (Gender gender : Gender.values()) {
            GreekRank rank = GreekRank.BETA;
            for (Werewolf werewolf : MergeSorter.sort(othersOfGender(gender), BY_LEVEL_DESCENDING)) {
                werewolf.setRank(rank);
                rank = rank.next();
            }
        }
        declareOmegas();
    }

    /**
     * Forms a new alpha couple around a male, with the adult female of highest level (possibly the
     * former alpha female). A former alpha female who is not chosen takes the rank of her former mate.
     *
     * @param male the new alpha male, an adult male of the pack
     * @throws IllegalArgumentException if the male is not an adult male of the pack
     */
    public void formAlphaCouple(Werewolf male) {
        if (!members.contains(male) || male.getGender() != Gender.MALE || !male.isAdult()) {
            throw new IllegalArgumentException(male.getName() + " cannot be the alpha male of " + name + ".");
        }
        Werewolf female = null;
        for (Werewolf werewolf : members) {
            if (werewolf.getGender() == Gender.FEMALE && werewolf.isAdult()
                    && (female == null || werewolf.level() > female.level())) {
                female = werewolf;
            }
        }
        AlphaCouple former = couple;
        if (former != null && former.female() != female) {
            former.female().setRank(former.male().getRank());
        }
        couple = new AlphaCouple(male, female);
        male.setRank(GreekRank.ALPHA);
        female.setRank(GreekRank.ALPHA);
    }

    /**
     * A werewolf tries to dominate another one of the pack.
     * <p>
     * The attempt is made only if the target is not the alpha female, the attacker considers the target
     * beatable (according to its impetuosity), and the target is above the attacker or is an omega; only
     * an adult male may challenge the alpha male. The attacker wins if its level is higher or if the
     * target is an omega: the winner's domination factor increases, the loser's decreases, and they swap
     * ranks (except with an omega). Winning against the alpha male forms a new alpha couple. Otherwise the
     * target is aggressive and the attacker's domination factor decreases.
     *
     * @param attacker the werewolf trying to dominate, member of the pack
     * @param target   the werewolf it wants to dominate, another member of the pack
     * @param howls    the howls emitted during the attempt are added to this list
     * @return the result of the attempt
     * @throws IllegalArgumentException if both are the same or one is not in the pack
     */
    public DominationResult attemptDomination(Werewolf attacker, Werewolf target, List<Howl> howls) {
        if (attacker == target || !members.contains(attacker) || !members.contains(target)) {
            throw new IllegalArgumentException("Both werewolves must be different members of " + name + ".");
        }
        if (!canAttempt(attacker, target)) {
            return DominationResult.NOT_ATTEMPTED;
        }
        howls.add(new DominationHowl(attacker, target));
        boolean targetIsOmega = target.getRank() == GreekRank.OMEGA;
        if (attacker.level() > target.level() || targetIsOmega) {
            attacker.dominate();
            target.submit();
            howls.add(new SubmissionHowl(target, attacker));
            if (!targetIsOmega) {
                GreekRank attackerRank = attacker.getRank();
                attacker.setRank(target.getRank());
                target.setRank(attackerRank);
            }
            if (target == couple.male()) {
                formAlphaCouple(attacker);
            }
            return DominationResult.SUCCESS;
        }
        attacker.submit();
        howls.add(new AggressivenessHowl(target, attacker));
        return DominationResult.FAILURE;
    }

    /**
     * Makes the werewolves whose domination factor is too low lose one rank, unless they are the last
     * of their gender with that rank. Alphas and omegas keep their rank.
     */
    public void decreaseRanks() {
        for (Werewolf werewolf : members) {
            GreekRank rank = werewolf.getRank();
            if (rank != GreekRank.ALPHA && rank != GreekRank.OMEGA
                    && werewolf.getDominationFactor() < DECLINE_THRESHOLD
                    && countWithRank(werewolf.getGender(), rank) > 1) {
                werewolf.setRank(rank.next());
            }
        }
    }

    /**
     * Declares omega the adults (except the alpha couple) whose strength is below
     * {@value #OMEGA_STRENGTH_PERCENT} % of the average strength of the pack.
     */
    public void declareOmegas() {
        int total = 0;
        for (Werewolf werewolf : members) {
            total += werewolf.getStrength();
        }
        for (Werewolf werewolf : members) {
            if (werewolf.isAdult() && werewolf.getRank() != GreekRank.ALPHA
                    && werewolf.getStrength() * 100 * members.size() < total * OMEGA_STRENGTH_PERCENT) {
                werewolf.setRank(GreekRank.OMEGA);
            }
        }
    }

    /**
     * The alpha couple has young: they join the pack as gamma (or beta if there is no beta yet).
     *
     * @param random    the source of randomness
     * @param maxNumber the maximum number of pups (room left in the enclosure)
     * @return the new members
     */
    public List<Werewolf> reproduce(RandomGenerator random, int maxNumber) {
        List<Werewolf> pups = couple.reproduce(random, maxNumber);
        GreekRank rank = hasRank(GreekRank.BETA) ? GreekRank.GAMMA : GreekRank.BETA;
        for (Werewolf pup : pups) {
            members.add(pup);
            pup.setPack(this);
            pup.setRank(rank);
        }
        return pups;
    }

    /**
     * Adds a solitary werewolf to the pack, at the lowest rank of its gender (just above the omegas).
     *
     * @param werewolf the newcomer, solitary
     * @throws IllegalArgumentException if it already has a pack
     */
    public void add(Werewolf werewolf) {
        if (!werewolf.isSolitary()) {
            throw new IllegalArgumentException(werewolf.getName() + " already has a pack.");
        }
        GreekRank lowest = GreekRank.ALPHA;
        for (Werewolf member : members) {
            GreekRank rank = member.getRank();
            if (member.getGender() == werewolf.getGender() && rank != GreekRank.OMEGA
                    && rank.ordinal() > lowest.ordinal()) {
                lowest = rank;
            }
        }
        members.add(werewolf);
        werewolf.setPack(this);
        werewolf.setRank(lowest.next());
    }

    /**
     * Removes a werewolf, which becomes solitary. If it was part of the alpha couple, the hierarchy is
     * rebuilt; if no adult couple is left, the pack has no couple any more and must be dissolved.
     *
     * @param werewolf the werewolf leaving
     * @throws IllegalArgumentException if it is not in the pack
     */
    public void remove(Werewolf werewolf) {
        if (!members.remove(werewolf)) {
            throw new IllegalArgumentException(werewolf.getName() + " is not in " + name + ".");
        }
        werewolf.setPack(null);
        werewolf.setRank(null);
        if (couple != null && (werewolf == couple.male() || werewolf == couple.female())) {
            if (canHaveCouple()) {
                createHierarchy();
            } else {
                couple = null;
            }
        }
    }

    /**
     * Dissolves the pack: every member becomes solitary.
     *
     * @return the former members
     */
    public List<Werewolf> dissolve() {
        List<Werewolf> former = new ArrayList<>(members);
        for (Werewolf werewolf : former) {
            werewolf.setPack(null);
            werewolf.setRank(null);
        }
        members.clear();
        couple = null;
        return former;
    }

    /**
     * Tells whether the pack still has an alpha couple.
     *
     * @return {@code false} if it must be dissolved
     */
    public boolean isViable() {
        return couple != null;
    }

    /**
     * Describes the pack.
     *
     * @return its name, its size and its alpha couple
     */
    public String describe() {
        return name + " (" + members.size() + " werewolves, "
                + (couple == null ? "no alpha couple" : couple.describe()) + ")";
    }

    /**
     * Describes the werewolves of the pack, from the highest rank to the lowest.
     *
     * @return one line per werewolf
     */
    public String showWerewolves() {
        StringBuilder text = new StringBuilder();
        List<Werewolf> byRank = MergeSorter.sort(members,
                Comparator.comparingInt((Werewolf werewolf) -> werewolf.getRank().ordinal()));
        for (Werewolf werewolf : byRank) {
            text.append("\n - ").append(werewolf.describe());
        }
        return text.toString();
    }

    /**
     * Gives the name.
     *
     * @return the name of the pack
     */
    public String getName() {
        return name;
    }

    /**
     * Gives the members, read-only.
     *
     * @return an unmodifiable view of the members
     */
    public List<Werewolf> getMembers() {
        return Collections.unmodifiableList(members);
    }

    /**
     * Gives the alpha couple.
     *
     * @return the alpha couple, or {@code null} if the pack has none any more
     */
    public AlphaCouple getCouple() {
        return couple;
    }

    private boolean canAttempt(Werewolf attacker, Werewolf target) {
        if (target == couple.female() || !attacker.considersBeatable(target)) {
            return false;
        }
        if (target == couple.male() && (attacker.getGender() != Gender.MALE || !attacker.isAdult())) {
            return false;
        }
        return target.getRank() == GreekRank.OMEGA || target.getRank().dominates(attacker.getRank());
    }

    private boolean canHaveCouple() {
        return strongestAdult(Gender.MALE) != null && strongestAdult(Gender.FEMALE) != null;
    }

    private Werewolf strongestAdult(Gender gender) {
        Werewolf strongest = null;
        for (Werewolf werewolf : members) {
            if (werewolf.getGender() == gender && werewolf.isAdult()
                    && (strongest == null || werewolf.getStrength() > strongest.getStrength())) {
                strongest = werewolf;
            }
        }
        return strongest;
    }

    private List<Werewolf> othersOfGender(Gender gender) {
        List<Werewolf> others = new ArrayList<>();
        for (Werewolf werewolf : members) {
            if (werewolf.getGender() == gender && werewolf.getRank() != GreekRank.ALPHA) {
                others.add(werewolf);
            }
        }
        return others;
    }

    private int countWithRank(Gender gender, GreekRank rank) {
        int count = 0;
        for (Werewolf werewolf : members) {
            if (werewolf.getGender() == gender && werewolf.getRank() == rank) {
                count++;
            }
        }
        return count;
    }

    private boolean hasRank(GreekRank rank) {
        for (Werewolf werewolf : members) {
            if (werewolf.getRank() == rank) {
                return true;
            }
        }
        return false;
    }
}
