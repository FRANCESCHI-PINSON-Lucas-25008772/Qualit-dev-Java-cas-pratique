package fr.amu.iut.santavillage.model.werewolf;

import fr.amu.iut.santavillage.exception.VillageException;
import fr.amu.iut.santavillage.model.building.Building;
import fr.amu.iut.santavillage.model.building.Enclosure;
import fr.amu.iut.santavillage.model.character.Character;
import fr.amu.iut.santavillage.model.character.Werewolf;
import fr.amu.iut.santavillage.model.common.Gender;
import fr.amu.iut.santavillage.model.werewolf.howl.BelongingHowl;
import fr.amu.iut.santavillage.model.werewolf.howl.Howl;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * Colony of werewolves: all the packs of the village, at most one per enclosure.
 * <p>
 * {@link #tick(List, RandomGenerator)} models the passing of time for the colony: new packs, mating
 * season, evolution of the hierarchies, aging, howls and transformations into humans.
 *
 * @author Mathis Lauriol-Torcq
 * @version 1.0
 */
public final class Colony {

    /** The mating season comes back every this number of turns (here every 2 days). */
    public static final int MATING_SEASON_PERIOD = 48;
    /** Chance, at each turn, that a domination is attempted in a pack. */
    public static final double DOMINATION_CHANCE = 0.3;
    /** Chance that an omega, or a werewolf that failed against the alpha male, leaves its pack. */
    public static final double LEAVE_PACK_CHANCE = 0.2;
    /** Chance, at each turn, that a werewolf grows older. */
    public static final double AGING_CHANCE = 0.01;
    /** Chance, at each turn, that a werewolf of a pack howls its belonging. */
    public static final double HOWL_CHANCE = 0.2;
    /** Chance that another pack answers a belonging howl. */
    public static final double OTHER_PACK_ANSWER_CHANCE = 0.5;
    /** Chance, at each turn, that a werewolf transforms into a human. */
    public static final double TRANSFORMATION_CHANCE = 0.02;

    private final Map<Enclosure, Pack> packs = new HashMap<>();
    private int turn;

    /** Creates an empty colony, at turn 0. */
    public Colony() {
        // The packs are created by the ticks.
    }

    /**
     * Makes one turn pass for the colony, in a fixed order.
     *
     * @param buildings the buildings of the village (only the enclosures matter)
     * @param random    the source of randomness
     * @return what happened, for display
     */
    public List<String> tick(List<? extends Building> buildings, RandomGenerator random) {
        turn++;
        List<Enclosure> enclosures = new ArrayList<>();
        for (Building building : buildings) {
            if (building instanceof Enclosure enclosure) {
                enclosures.add(enclosure);
            }
        }
        List<String> events = new ArrayList<>();
        events.addAll(createPacks(enclosures));
        if (isMatingSeason()) {
            events.addAll(reproduce(random));
        }
        events.addAll(evolveHierarchies(random));
        events.addAll(growOlder(enclosures, random));
        events.addAll(randomHowls(random));
        events.addAll(transformations(enclosures, random));
        return events;
    }

    /**
     * Creates a pack in each enclosure without pack where at least an adult male and an adult female are
     * solitary, and dissolves the packs that lost their alpha couple.
     *
     * @param enclosures the enclosures of the village
     * @return what happened
     */
    public List<String> createPacks(List<Enclosure> enclosures) {
        List<String> events = new ArrayList<>();
        for (Enclosure enclosure : enclosures) {
            Pack pack = packs.get(enclosure);
            if (pack != null && !pack.isViable()) {
                pack.dissolve();
                packs.remove(enclosure);
                events.add(pack.getName() + " has dissolved.");
            }
            if (!packs.containsKey(enclosure)) {
                List<Werewolf> solitaries = solitaryWerewolves(enclosure);
                if (hasAdult(solitaries, Gender.MALE) && hasAdult(solitaries, Gender.FEMALE)) {
                    Pack newPack = new Pack("Pack of " + enclosure.getName(), solitaries);
                    packs.put(enclosure, newPack);
                    events.add("A new pack is founded: " + newPack.describe() + ".");
                }
            }
        }
        return events;
    }

    /**
     * Broadcasts a howl to the whole colony, with all the answers it triggers.
     * <p>
     * The howls waiting to be heard are kept in a queue ({@link ArrayDeque}) instead of using recursion.
     * A set ({@link HashSet}) remembers who already answered, so that each werewolf answers only once.
     * Another pack may answer a belonging howl with its own belonging howl (by its alpha male).
     *
     * @param first  the first howl
     * @param random the source of randomness
     * @return every howl emitted, the first one included
     */
    public List<Howl> broadcast(Howl first, RandomGenerator random) {
        List<Howl> emitted = new ArrayList<>();
        Deque<Howl> waiting = new ArrayDeque<>();
        Set<Werewolf> answered = new HashSet<>();
        waiting.add(first);
        while (!waiting.isEmpty()) {
            Howl howl = waiting.poll();
            emitted.add(howl);
            for (Pack pack : packs.values()) {
                for (Werewolf werewolf : pack.getMembers()) {
                    if (!answered.contains(werewolf)) {
                        werewolf.hear(howl).ifPresent(answer -> {
                            answered.add(werewolf);
                            waiting.add(answer);
                        });
                    }
                }
            }
            if (howl instanceof BelongingHowl belonging && !belonging.response()) {
                for (Pack pack : packs.values()) {
                    Werewolf alpha = pack.getCouple().male();
                    if (pack != belonging.emitter().getPack() && alpha.canHear()
                            && random.nextDouble() < OTHER_PACK_ANSWER_CHANCE) {
                        emitted.add(new BelongingHowl(alpha, true));
                    }
                }
            }
        }
        return emitted;
    }

    /**
     * Describes the werewolves of all the packs.
     *
     * @return one block per pack
     */
    public String showAllWerewolves() {
        if (packs.isEmpty()) {
            return "No pack in the village.\n";
        }
        StringBuilder text = new StringBuilder();
        for (Pack pack : packs.values()) {
            text.append(pack.describe()).append(pack.showWerewolves()).append('\n');
        }
        return text.toString();
    }

    /**
     * Gives the packs.
     *
     * @return an unmodifiable view of the packs
     */
    public Collection<Pack> getPacks() {
        return Collections.unmodifiableCollection(packs.values());
    }

    /**
     * Gives the pack living in an enclosure.
     *
     * @param enclosure the enclosure
     * @return its pack, or {@code null} if there is none
     */
    public Pack getPackOf(Enclosure enclosure) {
        return packs.get(enclosure);
    }

    /**
     * Tells whether the current turn is in the mating season.
     *
     * @return {@code true} once every {@value #MATING_SEASON_PERIOD} turns
     */
    public boolean isMatingSeason() {
        return turn % MATING_SEASON_PERIOD == 0;
    }

    private List<String> reproduce(RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Map.Entry<Enclosure, Pack> entry : packs.entrySet()) {
            Enclosure enclosure = entry.getKey();
            int room = enclosure.getCapacity() - enclosure.getNumberOfCharacters();
            if (room > 0 && entry.getValue().isViable()) {
                List<Werewolf> pups = entry.getValue().reproduce(random, room);
                for (Werewolf pup : pups) {
                    addToEnclosure(enclosure, pup);
                }
                events.add(entry.getValue().getName() + " has " + pups.size() + " new pup(s).");
            }
        }
        return events;
    }

    private List<String> evolveHierarchies(RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Pack pack : packs.values()) {
            List<Werewolf> members = pack.getMembers();
            if (!pack.isViable() || members.size() < 2 || random.nextDouble() >= DOMINATION_CHANCE) {
                continue;
            }
            Werewolf attacker = members.get(random.nextInt(members.size()));
            Werewolf target = members.get(random.nextInt(members.size()));
            if (attacker == target) {
                continue;
            }
            boolean againstAlpha = target == pack.getCouple().male();
            List<Howl> howls = new ArrayList<>();
            DominationResult result = pack.attemptDomination(attacker, target, howls);
            for (Howl howl : howls) {
                events.add(howl.describe());
            }
            boolean mayLeave = (result == DominationResult.FAILURE && againstAlpha)
                    || attacker.getRank() == GreekRank.OMEGA;
            if (mayLeave && random.nextDouble() < LEAVE_PACK_CHANCE) {
                attacker.leavePack();
                events.add(attacker.getName() + " leaves " + pack.getName() + " and becomes solitary.");
            }
            if (pack.isViable()) {
                pack.decreaseRanks();
                pack.declareOmegas();
            }
        }
        return events;
    }

    private List<String> growOlder(List<Enclosure> enclosures, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Werewolf werewolf : allWerewolves(enclosures)) {
            if (werewolf.getAgeCategory() != AgeCategory.OLD && random.nextDouble() < AGING_CHANCE) {
                werewolf.growOlder();
                events.add(werewolf.getName() + " is now " + werewolf.getAgeCategory() + ".");
            }
        }
        return events;
    }

    private List<String> randomHowls(RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Pack pack : new ArrayList<>(packs.values())) {
            List<Werewolf> members = pack.getMembers();
            if (!members.isEmpty() && random.nextDouble() < HOWL_CHANCE) {
                Werewolf howler = members.get(random.nextInt(members.size()));
                for (Howl howl : broadcast(howler.howl(), random)) {
                    events.add(howl.describe());
                }
            }
        }
        return events;
    }

    private List<String> transformations(List<Enclosure> enclosures, RandomGenerator random) {
        List<String> events = new ArrayList<>();
        for (Enclosure enclosure : enclosures) {
            for (Werewolf werewolf : werewolvesIn(enclosure)) {
                werewolf.transformIntoWolf();
                if (random.nextDouble() < TRANSFORMATION_CHANCE) {
                    werewolf.transformIntoHuman();
                    events.add(werewolf.getName() + " transforms into a human.");
                    if (random.nextDouble() < leaveChance(werewolf)) {
                        werewolf.leavePack();
                        enclosure.removeCharacter(werewolf);
                        events.add(werewolf.getName() + " leaves the village for good.");
                    }
                }
            }
        }
        return events;
    }

    // The higher its level, the more a werewolf in human form is able to leave: level / 200, at most 1/2.
    private static double leaveChance(Werewolf werewolf) {
        return Math.min(0.5, Math.max(0, werewolf.level()) / 200.0);
    }

    private void addToEnclosure(Enclosure enclosure, Werewolf pup) {
        try {
            enclosure.addCharacter(pup);
        } catch (VillageException e) {
            // Cannot happen: the number of pups is limited by the room left. Keep the pack consistent.
            pup.leavePack();
        }
    }

    private static List<Werewolf> werewolvesIn(Enclosure enclosure) {
        List<Werewolf> werewolves = new ArrayList<>();
        Iterator<Character> iterator = enclosure.getCharacters().iterator();
        while (iterator.hasNext()) {
            if (iterator.next() instanceof Werewolf werewolf) {
                werewolves.add(werewolf);
            }
        }
        return werewolves;
    }

    private static List<Werewolf> allWerewolves(List<Enclosure> enclosures) {
        List<Werewolf> all = new ArrayList<>();
        for (Enclosure enclosure : enclosures) {
            all.addAll(werewolvesIn(enclosure));
        }
        return all;
    }

    private static List<Werewolf> solitaryWerewolves(Enclosure enclosure) {
        List<Werewolf> solitaries = new ArrayList<>();
        for (Werewolf werewolf : werewolvesIn(enclosure)) {
            if (werewolf.isSolitary()) {
                solitaries.add(werewolf);
            }
        }
        return solitaries;
    }

    private static boolean hasAdult(List<Werewolf> werewolves, Gender gender) {
        for (Werewolf werewolf : werewolves) {
            if (werewolf.getGender() == gender && werewolf.isAdult()) {
                return true;
            }
        }
        return false;
    }
}
