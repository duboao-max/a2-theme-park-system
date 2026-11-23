import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * The shared core of every attraction in the park.
 *
 * <p>Every attraction - ride or show - has exactly the same machinery: an
 * identifier, a name, a waiting line, a record of the visitors it has served, an
 * operator, a number of seats per cycle and a count of the cycles it has run.
 * That machinery is written once here, in an <b>abstract</b> class, so that no
 * subclass has to repeat it (inheritance + abstraction).</p>
 *
 * <p><b>Why abstract?</b> There is no such thing as a generic attraction: an
 * attraction is always either a {@link Ride} or a {@link Show}. Making the class
 * abstract means {@code new Attraction(...)} will not compile, so nobody can
 * create one of the kinds that do not exist.</p>
 *
 * <p><b>Template method.</b> {@link #runCycle()} is {@code final}: it owns the
 * recipe for running a cycle (check the operator, ask the subclass whether the
 * cycle may go ahead, take visitors from the line, move them into the history,
 * count the cycle). The only thing it cannot know is <i>which</i> cycle-specific
 * rule applies, so it calls {@link #specificRefusalReason()}, which each subclass
 * supplies. The shared steps stay in one place while each kind of attraction
 * keeps its own rule (polymorphism).</p>
 *
 * <p><b>Collections used here</b></p>
 * <ul>
 *   <li>{@code Queue<Visitor>} backed by a {@code LinkedList} for the waiting
 *       line: first in, first served; no fixed size; {@code offer}/{@code poll}
 *       are the natural operations. A {@code List} would allow jumping the queue
 *       and an {@code ArrayList} would have to shift every element on removal
 *       from the front.</li>
 *   <li>{@code List<Visitor>} backed by an {@code ArrayList} for the visit
 *       history: it grows without limit, keeps the order in which visitors were
 *       served, and allows the same visitor to appear more than once.</li>
 * </ul>
 *
 * @author Boao Du
 * @version 1.0
 */
public abstract class Attraction {

    /** The unique identifier of this attraction. Fixed for the object's life. */
    private final String id;

    /** The name of this attraction. */
    private final String name;

    /** How many visitors one cycle may serve. */
    private final int seatsPerCycle;

    /** The visitors waiting for this attraction, in the order they joined. */
    private final Queue<Visitor> waitingLine;

    /** The visitors this attraction has served, in the order they were served. */
    private final List<Visitor> visitHistory;

    /** The staff member currently operating this attraction, or null if none. */
    private Staff operator;

    /** How many cycles this attraction has run today. */
    private int cyclesRun;

    /**
     * Creates the shared state of an attraction.
     *
     * @param id            the unique identifier, digits only
     * @param name          the name of the attraction
     * @param seatsPerCycle how many visitors one cycle may serve, at least 1
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Attraction(String id, String name, int seatsPerCycle) {
        this.id = Validation.requireDigits(id, "Attraction id");
        this.name = Validation.requireText(name, "Attraction name");
        this.seatsPerCycle = Validation.requireRange(seatsPerCycle, 1, 500, "Seats per cycle");
        this.waitingLine = new LinkedList<>();
        this.visitHistory = new ArrayList<>();
        this.operator = null;
        this.cyclesRun = 0;
    }

    // ------------------------------------------------------------------
    // Basic accessors - all read-only from the outside
    // ------------------------------------------------------------------

    /**
     * Returns the unique identifier of this attraction.
     *
     * @return the identifier, digits only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of this attraction.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns how many visitors one cycle of this attraction may serve.
     *
     * @return the number of seats per cycle
     */
    public int getSeatsPerCycle() {
        return seatsPerCycle;
    }

    /**
     * Returns how many cycles this attraction has run today.
     *
     * @return the number of completed cycles
     */
    public int getCyclesRun() {
        return cyclesRun;
    }

    /**
     * Returns the staff member operating this attraction.
     *
     * @return the operator, or {@code null} if nobody is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Reports whether this attraction currently has an operator.
     *
     * @return {@code true} if an operator is assigned
     */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Returns how many visitors are waiting in line.
     *
     * @return the number of waiting visitors
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * Returns how many seats this attraction has served so far.
     *
     * <p>A "seat" is one attendance: a visitor who attends twice occupies two
     * seats, which is why the size of the history - not the number of distinct
     * people - is the right measure. Part 6 relies on this distinction.</p>
     *
     * @return the number of seats served
     */
    public int getServedSeatCount() {
        return visitHistory.size();
    }

    // ------------------------------------------------------------------
    // Operator management
    // ------------------------------------------------------------------

    /**
     * Assigns a staff member to operate this attraction.
     *
     * <p>The link is a field holding a reference to a {@code Staff} object, and
     * it starts as {@code null}, which is exactly how "no operator yet" is
     * represented. Assigning or removing one therefore needs no extra flag.</p>
     *
     * @param staff the staff member to assign, must not be null
     */
    public void assignOperator(Staff staff) {
        if (staff == null) {
            ConsoleLogger.warn("OPERATOR | " + getName() + " was given no staff member; nothing changed");
            return;
        }
        if (operator != null && !operator.equals(staff)) {
            ConsoleLogger.log("OPERATOR | " + operator.getName() + " is replaced by " + staff.getName()
                    + " at " + getName());
        }
        this.operator = staff;
        ConsoleLogger.log("OPERATOR | " + staff.getName() + " (" + staff.getRole() + ") is now operating "
                + getKind() + " '" + getName() + "'");
    }

    /**
     * Removes the current operator from this attraction, if there is one.
     */
    public void removeOperator() {
        if (operator == null) {
            ConsoleLogger.warn("OPERATOR | " + getName() + " has no operator to remove");
            return;
        }
        String previous = operator.getName();
        this.operator = null;
        ConsoleLogger.log("OPERATOR | " + previous + " has finished operating '" + getName()
                + "'; the attraction now has no operator");
    }

    // ------------------------------------------------------------------
    // Part 3 - the waiting line
    // ------------------------------------------------------------------

    /**
     * Adds a visitor to the end of the waiting line.
     *
     * @param visitor the visitor who decided to join the line, must not be null
     */
    public void joinWaitingLine(Visitor visitor) {
        if (visitor == null) {
            ConsoleLogger.warn("QUEUE | a null visitor cannot join the line at " + getName());
            return;
        }
        waitingLine.offer(visitor);
        ConsoleLogger.log("QUEUE | " + visitor.getName() + " (id " + visitor.getId() + ") joined '"
                + getName() + "' at position " + waitingLine.size());
    }

    /**
     * Removes and returns the visitor at the front of the waiting line.
     *
     * @return the visitor who should be served next, or {@code null} if the line
     *         is empty
     */
    public Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            ConsoleLogger.warn("QUEUE | nobody is waiting at " + getName()
                    + ", so there is no next visitor to serve");
            return null;
        }
        ConsoleLogger.log("QUEUE | " + next.getName() + " (id " + next.getId()
                + ") left the front of the line at '" + getName() + "'");
        return next;
    }

    /**
     * Prints every waiting visitor in the order they joined the line.
     *
     * <p>The queue is traversed with an enhanced {@code for} loop. Its iterator
     * walks the elements in insertion order, which is exactly the order in which
     * they will be served, and no element is removed by simply looking.</p>
     */
    public void displayWaitingLine() {
        StringBuilder text = new StringBuilder();
        text.append("QUEUE | waiting line for '").append(getName())
                .append("' (").append(waitingLine.size()).append(" visitor(s))");
        if (waitingLine.isEmpty()) {
            text.append(": empty");
        } else {
            int position = 1;
            for (Visitor visitor : waitingLine) {
                text.append("\n           ").append(position++).append(". ").append(visitor);
            }
        }
        ConsoleLogger.plain(text.toString());
    }

    /**
     * Returns a copy of the waiting line, front of the line first.
     *
     * <p>A copy is returned rather than the internal queue itself, so that code
     * outside the class can read the line but can never change it.</p>
     *
     * @return a new list holding the waiting visitors in order
     */
    public List<Visitor> getWaitingLineSnapshot() {
        return new ArrayList<>(waitingLine);
    }

    // ------------------------------------------------------------------
    // Part 4 - the visit history
    // ------------------------------------------------------------------

    /**
     * Records that this attraction has served a visitor.
     *
     * @param visitor the visitor who has been served, must not be null
     */
    public void recordVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            ConsoleLogger.warn("HISTORY | a null visitor cannot be recorded at " + getName());
            return;
        }
        visitHistory.add(visitor);
        ConsoleLogger.log("HISTORY | " + visitor.getName() + " (id " + visitor.getId()
                + ") is recorded in the history of '" + getName() + "' (now "
                + visitHistory.size() + " seat(s))");
    }

    /**
     * Checks whether a particular visitor already appears in the history.
     *
     * <p>{@code List.contains(...)} asks each element whether it equals the
     * argument, so this relies on the {@code equals} rule defined in
     * {@link Visitor}: the same identifier means the same person.</p>
     *
     * @param visitor the visitor to look for
     * @return {@code true} if the visitor appears at least once
     */
    public boolean hasServed(Visitor visitor) {
        if (visitor == null) {
            return false;
        }
        boolean found = visitHistory.contains(visitor);
        ConsoleLogger.log("HISTORY | '" + getName() + "' has " + (found ? "" : "not ")
                + "served " + visitor.getName() + " (id " + visitor.getId() + ")");
        return found;
    }

    /**
     * Prints how many visitors are in the history.
     */
    public void reportHistorySize() {
        ConsoleLogger.log("HISTORY | '" + getName() + "' has served " + visitHistory.size()
                + " seat(s) in " + cyclesRun + " cycle(s)");
    }

    /**
     * Prints every visitor in the history, in the order they were served.
     */
    public void displayVisitHistory() {
        ConsoleLogger.plain("HISTORY | visit history of '" + getName() + "' ("
                + visitHistory.size() + " seat(s), in the order served)");
        if (visitHistory.isEmpty()) {
            ConsoleLogger.plain("           the history is empty");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitHistory) {
            ConsoleLogger.plain("           " + position++ + ". " + visitor);
        }
    }

    /**
     * Prints the history ordered by the visitors' age.
     *
     * <p>The history must stay in service order, so it is never sorted in place.
     * A copy is taken and the copy is sorted; because {@link Visitor} implements
     * {@code Comparable}, the one-argument {@code Collections.sort(...)} uses the
     * visitor's own natural ordering.</p>
     */
    public void displayHistoryOrderedByAge() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered);
        ConsoleLogger.plain("HISTORY | '" + getName() + "' ordered by age (youngest first, "
                + ordered.size() + " seat(s))");
        int position = 1;
        for (Visitor visitor : ordered) {
            ConsoleLogger.plain("           " + position++ + ". age " + visitor.getAge()
                    + " - " + visitor.getName() + " (id " + visitor.getId() + ")");
        }
    }

    /**
     * Prints the history ordered by name, and then by ticket type.
     *
     * <p>Age cannot be used as the tie-breaker here because this ordering must be
     * independent of the age ordering above. An explicit {@code Comparator} is
     * used instead: it compares the names first, and only when two visitors share
     * a name does it fall back to the ticket type - which is a second, different
     * piece of visitor information.</p>
     */
    public void displayHistoryOrderedByNameThenTicket() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered, new Comparator<Visitor>() {
            @Override
            public int compare(Visitor first, Visitor second) {
                int byName = first.getName().compareToIgnoreCase(second.getName());
                if (byName != 0) {
                    return byName;
                }
                return first.getTicketType().compareTo(second.getTicketType());
            }
        });
        ConsoleLogger.plain("HISTORY | '" + getName() + "' ordered by name, then ticket type ("
                + ordered.size() + " seat(s))");
        int position = 1;
        for (Visitor visitor : ordered) {
            ConsoleLogger.plain("           " + position++ + ". " + visitor.getName()
                    + " - " + visitor.getTicketType().getLabel() + " (id " + visitor.getId() + ")");
        }
    }

    /**
     * Returns a copy of the visit history, in the order visitors were served.
     *
     * @return a new list holding the served visitors
     */
    public List<Visitor> getVisitHistory() {
        return new ArrayList<>(visitHistory);
    }

    // ------------------------------------------------------------------
    // Part 5 - operating the attraction
    // ------------------------------------------------------------------

    /**
     * Runs one cycle of this attraction.
     *
     * <p>This is the template method. The recipe is the same for every kind of
     * attraction and is therefore written once, here; the point at which the two
     * kinds differ is delegated to {@link #specificRefusalReason()}.</p>
     *
     * @return {@code true} if the cycle ran, {@code false} if it was refused
     */
    public final boolean runCycle() {
        // Rule shared by every attraction: nothing runs without an operator.
        if (operator == null) {
            ConsoleLogger.warn("CYCLE | '" + getName()
                    + "' refused to run: no operator is assigned");
            return false;
        }

        // Rule that each kind of attraction supplies for itself.
        String refusal = specificRefusalReason();
        if (refusal != null) {
            ConsoleLogger.warn("CYCLE | '" + getName() + "' refused to run: " + refusal);
            return false;
        }

        int seatsToServe = Math.min(seatsPerCycle, waitingLine.size());
        ConsoleLogger.log("CYCLE | '" + getName() + "' starts cycle " + (cyclesRun + 1)
                + " (" + seatsToServe + " seat(s) to be " + getServingVerb()
                + " by " + operator.getName() + ")");

        if (seatsToServe == 0) {
            ConsoleLogger.log("CYCLE | the performance at '" + getName()
                    + "' goes ahead to an empty house");
        }

        // Move visitors from the front of the line into the history.
        for (int i = 0; i < seatsToServe; i++) {
            Visitor visitor = waitingLine.poll();
            visitHistory.add(visitor);
            ConsoleLogger.log("CYCLE | " + visitor.getName() + " (id " + visitor.getId() + ", age "
                    + visitor.getAge() + ") was " + getServingVerb() + " at '" + getName() + "'");
        }

        cyclesRun++;
        ConsoleLogger.log("CYCLE | cycle " + cyclesRun + " at '" + getName() + "' completed with "
                + seatsToServe + " seat(s); " + waitingLine.size() + " still waiting, "
                + visitHistory.size() + " seat(s) served today");
        return true;
    }

    /**
     * Returns the reason why a cycle cannot run for this kind of attraction.
     *
     * <p>Each subclass decides its own rule. Returning {@code null} means "this
     * attraction is willing to run"; returning a message means "refuse, and tell
     * the console why".</p>
     *
     * @return {@code null} if a cycle may run, otherwise the reason it may not
     */
    protected abstract String specificRefusalReason();

    /**
     * Returns the verb used when a visitor is served, for readable log messages.
     *
     * @return {@code "dispatched"} for a ride, {@code "admitted"} for a show
     */
    protected abstract String getServingVerb();

    /**
     * Returns the kind of attraction, used in log messages and in the backup file.
     *
     * @return {@code "Ride"} or {@code "Show"}
     */
    public abstract String getKind();

    /**
     * Sets the number of cycles already run.
     *
     * <p>Only used when a park is restored from a backup file, so that the day's
     * tally continues from where it left off rather than restarting at zero.</p>
     *
     * @param cyclesRun the number of cycles to record, zero or more
     */
    public void restoreCyclesRun(int cyclesRun) {
        if (cyclesRun < 0) {
            ConsoleLogger.warn("CYCLE | a negative cycle count cannot be restored; the value was ignored");
            return;
        }
        this.cyclesRun = cyclesRun;
    }

    /**
     * Returns the shared details of this attraction, plus whatever the subclass
     * adds.
     *
     * @return a description of this attraction
     */
    @Override
    public String toString() {
        return getKind() + "[id=" + id
                + ", name=" + name
                + ", seatsPerCycle=" + seatsPerCycle
                + ", cyclesRun=" + cyclesRun
                + ", waiting=" + waitingLine.size()
                + ", servedSeats=" + visitHistory.size()
                + ", operator=" + (operator == null ? "none" : operator.getName() + " (" + operator.getId() + ")")
                + getExtraDetails() + "]";
    }

    /**
     * Returns the subclass-specific details that {@link #toString()} should
     * append. The default is nothing.
     *
     * @return a string that starts with a comma, or an empty string
     */
    protected String getExtraDetails() {
        return "";
    }
}
