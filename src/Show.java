/**
 * A show, such as a live performance on a stage.
 *
 * <p>A show inherits the same attraction machinery as a {@link Ride} - waiting
 * line, history, operator, cycles - but it behaves differently in two ways:</p>
 * <ol>
 *   <li><b>It runs whether or not anybody is waiting.</b> A performance goes
 *       ahead even to an empty house, and an empty performance still counts as a
 *       cycle. That is the whole of
 *       {@link #specificRefusalReason()}: only the shared operator rule can stop
 *       it.</li>
 *   <li><b>It is not inspectable.</b> A show is just performers on a stage, so it
 *       does not implement {@link Inspectable} at all - which is precisely why
 *       "inspectable" had to be a separate contract rather than something every
 *       attraction inherits.</li>
 * </ol>
 *
 * @author Boao Du
 * @version 1.0
 */
public class Show extends Attraction {

    /** How long one performance lasts, in minutes. */
    private final int durationMinutes;

    /** How many performers appear in the show. */
    private final int performerCount;

    /**
     * Creates a show.
     *
     * @param id              the unique identifier, digits only
     * @param name            the name of the show
     * @param seatsPerCycle   how many visitors one performance may admit, at least 1
     * @param durationMinutes how long one performance lasts, in minutes
     * @param performerCount  how many performers appear in the show
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Show(String id, String name, int seatsPerCycle, int durationMinutes, int performerCount) {
        super(id, name, seatsPerCycle);
        this.durationMinutes = Validation.requireRange(durationMinutes, 1, 600, "Duration");
        this.performerCount = Validation.requireRange(performerCount, 1, 500, "Performer count");
    }

    /**
     * Returns how long one performance lasts.
     *
     * @return the duration in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Returns how many performers appear in the show.
     *
     * @return the number of performers
     */
    public int getPerformerCount() {
        return performerCount;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A show never refuses on its own account: the house may be empty and the
     * performance still goes ahead. Only the shared operator rule can stop it,
     * and that rule is checked by {@code Attraction.runCycle()}.</p>
     *
     * @return always {@code null}
     */
    @Override
    protected String specificRefusalReason() {
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "admitted"}
     */
    @Override
    protected String getServingVerb() {
        return "admitted";
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Show"}
     */
    @Override
    public String getKind() {
        return "Show";
    }

    /**
     * {@inheritDoc}
     *
     * @return the extra show details, starting with a comma
     */
    @Override
    protected String getExtraDetails() {
        return ", duration=" + durationMinutes + "min"
                + ", performers=" + performerCount;
    }
}
