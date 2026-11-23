/**
 * A toilet block in the park.
 *
 * <p><b>This class deliberately does not extend {@code Attraction}.</b> A toilet
 * is a facility: it has no waiting line, no seats per cycle, no operator and no
 * visit history, so putting it under the attraction hierarchy would force it to
 * inherit behaviour it cannot honour. It shares nothing with a ride except the
 * one thing that really matters to the staff: it must be inspected from time to
 * time.</p>
 *
 * <p>That single shared idea is the {@link Inspectable} interface. Because both
 * this class and {@link Ride} implement it, a member of staff can inspect either
 * of them with the same call, {@code staff.performInspection(...)}, and the park
 * can add car parks or first-aid stations later without changing any existing
 * class.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** The identifier of this facility. Digits only. */
    private final String id;

    /** Where in the park this toilet block is. */
    private final String location;

    /** Whether the block is closed because a cleaning inspection is underway. */
    private boolean closed;

    /** The report of the most recent inspection. */
    private String lastInspectionReport;

    /** How many inspections this block has had today. */
    private int inspectionCount;

    /**
     * Creates a toilet block.
     *
     * @param id       the identifier, digits only
     * @param location where in the park the block is
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Toilet(String id, String location) {
        this.id = Validation.requireDigits(id, "Toilet id");
        this.location = Validation.requireText(location, "Location");
        this.closed = false;
        this.lastInspectionReport = "No inspection has been carried out yet.";
        this.inspectionCount = 0;
    }

    /**
     * Returns the identifier of this facility.
     *
     * @return the identifier, digits only
     */
    public String getId() {
        return id;
    }

    /**
     * Returns where in the park this block is.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns how many inspections this block has had today.
     *
     * @return the number of inspections
     */
    public int getInspectionCount() {
        return inspectionCount;
    }

    // ------------------------------------------------------------------
    // Inspectable
    // ------------------------------------------------------------------

    /**
     * {@inheritDoc}
     *
     * @return a name that identifies this facility in inspection messages
     */
    @Override
    public String getInspectionName() {
        return "Toilet block at " + location;
    }

    /**
     * {@inheritDoc}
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
     * @return {@code true} if the block is closed
     */
    @Override
    public boolean isClosed() {
        return closed;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A toilet records a cleanliness inspection rather than a technical one -
     * the same contract, honoured in the way that suits this particular item.</p>
     */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        inspectionCount++;
        lastInspectionReport = "CLEANLINESS inspection #" + inspectionCount + " by " + inspectorName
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
     * @return {@code "OPEN"} or {@code "CLOSED - cleaning inspection in progress"}
     */
    @Override
    public String getUsageStatus() {
        if (closed) {
            return "CLOSED - cleaning inspection in progress";
        }
        return "OPEN";
    }

    /**
     * Returns every detail of this facility in a readable form.
     *
     * @return a description of this facility
     */
    @Override
    public String toString() {
        return "Toilet[id=" + id
                + ", location=" + location
                + ", status=" + getUsageStatus()
                + ", inspections=" + inspectionCount + "]";
    }
}
