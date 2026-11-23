import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The park itself: the whole collection of attractions, managed together.
 *
 * <p>Parts 3-5 work on one attraction at a time. This class is the step up to the
 * whole park, and it needs three different collections to do its job, each chosen
 * for a different reason:</p>
 *
 * <table border="1">
 *   <caption>Collections used in this class</caption>
 *   <tr><th>Need</th><th>Collection</th><th>Why</th></tr>
 *   <tr>
 *     <td>Find any attraction by its identifier</td>
 *     <td>{@code Map<String, Attraction>} ({@code LinkedHashMap})</td>
 *     <td>A map associates the identifier with the attraction, so a lookup is a
 *         single step instead of a search through every attraction. A
 *         {@code LinkedHashMap} is used rather than a plain {@code HashMap}
 *         because it also remembers the order in which the attractions were
 *         registered, which makes every report read in a stable, meaningful
 *         order.</td>
 *   </tr>
 *   <tr>
 *     <td>Count the distinct visitors the park admitted today</td>
 *     <td>{@code Set<Visitor>} ({@code HashSet})</td>
 *     <td>A set refuses duplicates: adding the same visitor twice has no effect,
 *         so a visitor who attended three attractions is counted once. That is
 *         exactly the opposite of an attraction's history, which is a
 *         {@code List} precisely because the same visitor may legitimately
 *         appear there several times.</td>
 *   </tr>
 *   <tr>
 *     <td>Hand the attractions to other code</td>
 *     <td>{@code List<Attraction>}</td>
 *     <td>A copy is returned so callers can read the park but cannot add to or
 *         remove from it behind the class's back.</td>
 *   </tr>
 * </table>
 *
 * <p><b>Part 8:</b> the park also holds the single park-wide tally of visitors
 * served. When several attractions run at once, every one of them updates this
 * one field, so it is guarded by {@code synchronized} methods (see
 * {@link #addServedSeats(int)}).</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public class ThemePark {

    /** The name of the park. */
    private final String name;

    /** All attractions, keyed by identifier, in the order they were registered. */
    private final Map<String, Attraction> attractions;

    /** The park-wide tally of seats served, updated by every attraction. */
    private int servedSeatsParkWide;

    /**
     * Creates an empty park.
     *
     * @param name the name of the park, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public ThemePark(String name) {
        this.name = Validation.requireText(name, "Park name");
        this.attractions = new LinkedHashMap<>();
        this.servedSeatsParkWide = 0;
    }

    /**
     * Returns the name of the park.
     *
     * @return the park name
     */
    public String getName() {
        return name;
    }

    /**
     * Adds an attraction to the park.
     *
     * <p>The identifier is the key of the map, so a duplicate identifier would
     * silently replace an existing attraction. That is refused explicitly
     * instead: the map is only safe because the keys are unique.</p>
     *
     * @param attraction the attraction to register, must not be null
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            ConsoleLogger.warn("PARK | a null attraction cannot be registered at " + name);
            return;
        }
        if (attractions.containsKey(attraction.getId())) {
            ConsoleLogger.warn("PARK | an attraction with id " + attraction.getId()
                    + " is already registered at " + name + "; the new one was not added");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        ConsoleLogger.log("PARK | registered " + attraction.getKind() + " '" + attraction.getName()
                + "' (id " + attraction.getId() + ") with " + name);
    }

    /**
     * Looks up an attraction by its identifier.
     *
     * <p>One call on the map, no loop: the map is what makes the lookup direct
     * rather than a search.</p>
     *
     * @param id the identifier to look for
     * @return the attraction with that identifier, or {@code null} if there is none
     */
    public Attraction findAttraction(String id) {
        if (id == null || id.trim().isEmpty()) {
            ConsoleLogger.warn("PARK | an empty identifier cannot be looked up");
            return null;
        }
        Attraction found = attractions.get(id.trim());
        if (found == null) {
            ConsoleLogger.warn("PARK | no attraction with id " + id + " is registered at " + name);
            return null;
        }
        ConsoleLogger.log("PARK | lookup for id " + id + " found " + found.getKind()
                + " '" + found.getName() + "'");
        return found;
    }

    /**
     * Returns how many attractions the park holds.
     *
     * @return the number of registered attractions
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Returns a copy of the park's attractions, in registration order.
     *
     * @return a new list holding every attraction
     */
    public List<Attraction> getAttractions() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Returns a read-only view of the identifier-to-attraction map.
     *
     * @return the collection of registered attractions
     */
    public Collection<Attraction> getAllAttractionsView() {
        return new ArrayList<>(attractions.values());
    }

    /**
     * Prints how many seats each attraction has served so far.
     *
     * <p>The count is the size of the attraction's history, so a visitor who
     * attended twice occupies two seats.</p>
     */
    public void reportSeatCounts() {
        ConsoleLogger.plain("PARK | seat counts for " + name);
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            int seats = attraction.getServedSeatCount();
            total += seats;
            ConsoleLogger.plain("           " + attraction.getKind() + " '" + attraction.getName()
                    + "' (id " + attraction.getId() + ") served " + seats
                    + " seat(s) in " + attraction.getCyclesRun() + " cycle(s)");
        }
        ConsoleLogger.plain("           total seats served across the park: " + total);
    }

    /**
     * Counts how many distinct visitors the park has admitted today.
     *
     * <p>Every visitor from every attraction's history is poured into one
     * {@code HashSet}. The set keeps only one copy of each visitor, and it decides
     * what a copy is by calling {@code equals} and {@code hashCode}, which
     * {@link Visitor} bases on the identifier alone. A visitor who attended three
     * attractions therefore adds one to the count, not three.</p>
     *
     * @return the number of distinct visitors admitted
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinctVisitors = new HashSet<>();
        int totalSeats = 0;
        for (Attraction attraction : attractions.values()) {
            List<Visitor> history = attraction.getVisitHistory();
            totalSeats += history.size();
            distinctVisitors.addAll(history);
        }
        ConsoleLogger.log("PARK | " + totalSeats + " seat(s) were served by "
                + distinctVisitors.size() + " distinct visitor(s) at " + name);
        return distinctVisitors.size();
    }

    /**
     * Adds to the park-wide tally of seats served.
     *
     * <p><b>Why {@code synchronized}?</b> In Part 8 several attractions update
     * this field at the same time. The statement {@code servedSeatsParkWide +=
     * seats} is not a single, uninterruptible action: the value is read, the
     * addition is done, and the result is written back. If two threads interleave
     * those three steps, both can read the same old value and one update is lost -
     * the final total comes out too low. Marking the method {@code synchronized}
     * allows only one thread at a time to run it, so every update is applied to
     * the latest value and the final count is always correct.</p>
     *
     * @param seats the number of seats served by one cycle
     */
    public synchronized void addServedSeats(int seats) {
        if (seats < 0) {
            return;
        }
        servedSeatsParkWide += seats;
    }

    /**
     * Returns the park-wide tally of seats served.
     *
     * <p>This getter is {@code synchronized} as well, so a thread can never read
     * the tally half-way through another thread's update.</p>
     *
     * @return the number of seats served across the whole park
     */
    public synchronized int getServedSeatsParkWide() {
        return servedSeatsParkWide;
    }

    /**
     * Resets the park-wide tally to zero, for example before a fresh run.
     */
    public synchronized void resetServedSeatsParkWide() {
        servedSeatsParkWide = 0;
    }

    /**
     * Returns the sum of every attraction's history, calculated independently of
     * the park-wide tally.
     *
     * <p>The two numbers should always agree once the parallel run has finished;
     * comparing them is a check that no update to the shared tally was lost.</p>
     *
     * @return the total number of seats recorded in all histories
     */
    public int calculateSeatsFromHistories() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getServedSeatCount();
        }
        return total;
    }

    /**
     * Returns a short description of the park.
     *
     * @return the park name, the number of attractions and the park-wide tally
     */
    @Override
    public String toString() {
        return "ThemePark[name=" + name + ", attractions=" + attractions.size()
                + ", seatsServedParkWide=" + servedSeatsParkWide + "]";
    }
}
