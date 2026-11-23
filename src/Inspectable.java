/**
 * The contract for anything in the park that staff must inspect for safety.
 *
 * <p><b>Why an interface and not a superclass?</b> A ride and a toilet have to
 * be inspectable, but they share no common ancestor: a ride is an
 * {@link Attraction}, a toilet is a facility and not an attraction at all. Java
 * only allows a class to extend one parent, so the reusable contract has to be an
 * <i>interface</i>. Car parks and first-aid stations can join later simply by
 * implementing this interface, without touching the attraction hierarchy.</p>
 *
 * <p><b>What belongs in the contract?</b> Only what any inspectable thing can
 * honestly promise, whatever it is: it can be closed while the inspection is
 * underway, reopened afterwards, and it can record and report an inspection. The
 * waiting line, the operator and the serving of visitors are attraction concerns
 * and are deliberately <i>not</i> here, because a toilet could never honour
 * them.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public interface Inspectable {

    /**
     * Returns a name that identifies this item in inspection messages.
     *
     * @return a readable name, for example {@code "Ride 'Thunder Coaster'"}
     */
    String getInspectionName();

    /**
     * Closes this item for the duration of an inspection so that it cannot be
     * used until the inspection is finished.
     */
    void closeForInspection();

    /**
     * Reopens this item once the inspection is complete.
     */
    void openForUse();

    /**
     * Reports whether this item is currently closed.
     *
     * @return {@code true} if the item is closed and may not be used
     */
    boolean isClosed();

    /**
     * Records the outcome of an inspection inside the item itself.
     *
     * @param inspectorName the name of the staff member who carried it out
     * @param passed        {@code true} if the item passed
     * @param notes         a short note describing what was checked
     */
    void recordInspection(String inspectorName, boolean passed, String notes);

    /**
     * Returns the report of the most recent inspection.
     *
     * @return the last inspection report, or a message saying that no inspection
     *         has taken place yet
     */
    String getLastInspectionReport();

    /**
     * Returns the current usage status of this item.
     *
     * @return a short status such as {@code "OPEN"} or
     *         {@code "CLOSED - inspection in progress"}
     */
    String getUsageStatus();
}
