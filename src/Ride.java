/**
 * A ride, such as a roller coaster or a merry-go-round.
 *
 * <p>A ride inherits all of the attraction machinery from {@link Attraction} -
 * the waiting line, the history, the operator, the cycles - and adds only what
 * makes it a ride: a minimum height for safety, and the fact that it is
 * {@link Inspectable} for technical reasons.</p>
 *
 * <p><b>The rule that makes a ride a ride:</b> it only runs when somebody is
 * waiting. A ride that leaves an empty station is pointless, so
 * {@link #specificRefusalReason()} refuses the cycle when the line is empty or
 * when a technical inspection is underway.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** The minimum height, in centimetres, a visitor needs to ride. */
    private final int minimumHeightCm;

    /** Whether the ride is closed because an inspection is underway. */
    private boolean closed;

    /** The report of the most recent inspection. */
    private String lastInspectionReport;

    /** How many inspections this ride has had today. */
    private int inspectionCount;

    /**
     * Creates a ride.
     *
     * @param id              the unique identifier, digits only
     * @param name            the name of the ride
     * @param seatsPerCycle   how many visitors one dispatch may carry, at least 1
     * @param minimumHeightCm the minimum rider height in centimetres
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Ride(String id, String name, int seatsPerCycle, int minimumHeightCm) {
        super(id, name, seatsPerCycle);
        this.minimumHeightCm = Validation.requireRange(minimumHeightCm, 0, 250, "Minimum height");
        this.closed = false;
        this.lastInspectionReport = "No inspection has been carried out yet.";
        this.inspectionCount = 0;
    }

    /**
     * Returns the minimum height a visitor needs to ride.
     *
     * @return the minimum height in centimetres
     */
    public int getMinimumHeightCm() {
        return minimumHeightCm;
    }

    /**
     * Returns how many inspections this ride has had today.
     *
     * @return the number of inspections
     */
    public int getInspectionCount() {
        return inspectionCount;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A ride refuses to run when a technical inspection is underway, or when
     * there is nobody waiting. An operator is required as well, but that rule is
     * shared by every attraction and is therefore checked by
     * {@code Attraction.runCycle()} before this method is called.</p>
     *
     * @return {@code null} if the ride may run, otherwise the reason it may not
     */
    @Override
    protected String specificRefusalReason() {
        if (closed) {
            return "it is closed for a technical inspection";
        }
        if (getWaitingCount() == 0) {
            return "there is nobody waiting in the line";
        }
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "dispatched"}
     */
    @Override
    protected String getServingVerb() {
        return "dispatched";
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Ride"}
     */
    @Override
    public String getKind() {
        return "Ride";
    }

    /**
     * {@inheritDoc}
     *
     * @return the extra ride details, starting with a comma
     */
    @Override
    protected String getExtraDetails() {
        return ", minimumHeight=" + minimumHeightCm + "cm"
                + ", status=" + getUsageStatus()
                + ", inspections=" + inspectionCount;
    }

    // ------------------------------------------------------------------
    // Inspectable - a ride can be inspected for technical reasons
    // ------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * @return a name that identifies this ride in inspection messages
     */
    @Override
    public String getInspectionName() {
        return "Ride '" + getName() + "'";
    }

    /**
     * {@inheritDoc}
     *
     * <p>While the flag is set, {@link #specificRefusalReason()} refuses every
     * cycle, so the ride genuinely cannot be used during the inspection.</p>
     */
    @Override
    public void closeForInspection() {
        this.closed = true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void openForUse() {
        this.closed = false;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} if the ride is closed for inspection
     */
    @Override
    public boolean isClosed() {
        return closed;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A ride records the outcome as a technical inspection, because that is
     * the only kind of inspection a ride needs.</p>
     */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        inspectionCount++;
        lastInspectionReport = "TECHNICAL inspection #" + inspectionCount + " by " + inspectorName
                + " - " + (passed ? "PASSED" : "FAILED")
                + (notes == null || notes.trim().isEmpty() ? "" : " (" + notes + ")");
    }

    /**
     * {@inheritDoc}
     *
     * @return the most recent inspection report
     */
    @Override
    public String getLastInspectionReport() {
        return lastInspectionReport;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "OPEN"} or {@code "CLOSED - technical inspection in progress"}
     */
    @Override
    public String getUsageStatus() {
        if (closed) {
            return "CLOSED - technical inspection in progress";
        }
        return "OPEN";
    }
}
