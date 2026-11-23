/**
 * A visitor to the park.
 *
 * <p>A visitor extends {@link Person} and adds the information that is specific
 * to a visitor: the type of ticket they hold and whether they hold a fast pass.</p>
 *
 * <p><b>Three things make this class special:</b></p>
 * <ul>
 *   <li><b>Ordering by age.</b> The class implements {@code Comparable<Visitor>},
 *       so visitors can be sorted by age with {@code Collections.sort(...)} or
 *       held in a {@code TreeSet}, with no external comparator needed.</li>
 *   <li><b>Identity.</b> {@link #equals(Object)} and {@link #hashCode()} are
 *       overridden to compare the identifier only. Two visitor objects are the
 *       same person exactly when they carry the same id. That is what lets a
 *       {@code HashSet} (Part 6) count a visitor who attended three attractions
 *       only once, and what lets a {@code List} (Part 4) answer
 *       "have we already served this person?" with {@code contains(...)}.</li>
 *   <li><b>Read-only identity, controlled change.</b> Fields are private; the
 *       ticket type and fast pass are {@code final}, because a ticket does not
 *       change during the day.</li>
 * </ul>
 *
 * @author Boao Du
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** The type of ticket this visitor holds. */
    private final TicketType ticketType;

    /** Whether this visitor holds a fast pass. */
    private final boolean fastPass;

    /**
     * Creates a visitor.
     *
     * @param id         the visitor identifier, digits only
     * @param name       the full name of the visitor
     * @param age        the age of the visitor in whole years
     * @param ticketType the type of ticket held, must not be null
     * @param fastPass   whether the visitor holds a fast pass
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Visitor(String id, String name, int age, TicketType ticketType, boolean fastPass) {
        super(id, name, age);
        if (ticketType == null) {
            throw new IllegalArgumentException("Ticket type must not be null");
        }
        this.ticketType = ticketType;
        this.fastPass = fastPass;
    }

    /**
     * Creates an adult visitor without a fast pass.
     *
     * <p>An overloaded constructor is worthwhile for visitors because the great
     * majority of walk-up guests are adults on a standard ticket; the caller
     * only has to state the unusual details.</p>
     *
     * @param id   the visitor identifier, digits only
     * @param name the full name of the visitor
     * @param age  the age of the visitor in whole years
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, TicketType.ADULT, false);
    }

    /**
     * Returns the type of ticket this visitor holds.
     *
     * @return the ticket type
     */
    public TicketType getTicketType() {
        return ticketType;
    }

    /**
     * Reports whether this visitor holds a fast pass.
     *
     * @return {@code true} if the visitor holds a fast pass
     */
    public boolean hasFastPass() {
        return fastPass;
    }

    /**
     * Compares this visitor with another by age.
     *
     * <p>Providing this method means the visitor class itself knows how it should
     * be ordered, so {@code Collections.sort(listOfVisitors)} simply works. The
     * identifier is used as a tie-breaker so that two visitors of the same age
     * always come out in a predictable order, which keeps the printed output
     * stable.</p>
     *
     * @param other the visitor to compare against
     * @return a negative number if this visitor is younger, zero if the ages are
     *         equal, a positive number if this visitor is older
     * @throws IllegalArgumentException if {@code other} is null
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare a visitor with null");
        }
        int byAge = Integer.compare(this.getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return this.getId().compareTo(other.getId());
    }

    /**
     * Decides whether another object refers to the same person as this visitor.
     *
     * <p>Two visitors are the same person when they have the same identifier. The
     * name and the age are deliberately ignored: a corrected spelling of a name
     * must not turn one person into two. This is the rule that every Java
     * collection uses when it asks "am I already holding this element?".</p>
     *
     * @param other the object to compare with
     * @return {@code true} if the other object is a visitor with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor otherVisitor = (Visitor) other;
        return this.getId().equals(otherVisitor.getId());
    }

    /**
     * Returns a hash code that is consistent with {@link #equals(Object)}.
     *
     * <p>Collections such as {@code HashSet} and {@code HashMap} place objects
     * into buckets by hash code, so two equal visitors must produce the same
     * hash. Deriving it from the identifier alone guarantees that.</p>
     *
     * @return the hash code of the visitor identifier
     */
    @Override
    public int hashCode() {
        return getId().hashCode();
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Visitor"}
     */
    @Override
    public String getPersonType() {
        return "Visitor";
    }

    /**
     * Returns every detail of this visitor in a readable form.
     *
     * @return a description of this visitor
     */
    @Override
    public String toString() {
        return "Visitor[id=" + getId()
                + ", name=" + getName()
                + ", age=" + getAge()
                + ", ticket=" + ticketType.getLabel()
                + ", fastPass=" + (fastPass ? "yes" : "no") + "]";
    }
}
