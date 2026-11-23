/**
 * One attraction's worth of work, packaged so that it can be handed to a thread.
 *
 * <p>Implementing {@link Runnable} is what turns an attraction into a task: the
 * class holds everything the work needs - which attraction to run, which park to
 * update, and how many cycles to carry out - and does the whole job inside
 * {@link #run()}. The main program never calls {@code run()} directly; it gives
 * the task to an executor, which calls it on a worker thread.</p>
 *
 * <p><b>Why the tally needs care:</b> every task adds to the same park-wide total
 * at almost the same moment. The addition itself is guarded inside
 * {@code ThemePark.addServedSeats(int)}, so no update can be lost even though the
 * tasks run at the same time.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public class AttractionRunner implements Runnable {

    /** How long each task pauses between cycles, in milliseconds. */
    private static final int PAUSE_BETWEEN_CYCLES_MS = 150;

    /** The attraction this task operates. */
    private final Attraction attraction;

    /** The park whose park-wide tally this task keeps up to date. */
    private final ThemePark park;

    /** How many cycles this task should attempt. */
    private final int cyclesToRun;

    /**
     * Creates a task.
     *
     * @param attraction  the attraction to operate
     * @param park        the park whose tally is updated after each cycle
     * @param cyclesToRun how many cycles to attempt, at least 1
     * @throws IllegalArgumentException if an argument is invalid
     */
    public AttractionRunner(Attraction attraction, ThemePark park, int cyclesToRun) {
        if (attraction == null) {
            throw new IllegalArgumentException("An attraction is required");
        }
        if (park == null) {
            throw new IllegalArgumentException("A park is required");
        }
        this.attraction = attraction;
        this.park = park;
        this.cyclesToRun = Validation.requireRange(cyclesToRun, 1, 100, "Cycles to run");
    }

    /**
     * Runs the attraction for the requested number of cycles on the current
     * thread.
     *
     * <p>After each cycle that actually ran, the number of seats it served is
     * added to the shared park-wide tally. The pause between cycles is what makes
     * the two tasks genuinely overlap in time instead of finishing one after the
     * other.</p>
     */
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        ConsoleLogger.log("THREAD | " + threadName + " started operating '" + attraction.getName()
                + "' for " + cyclesToRun + " cycle(s)");

        for (int cycle = 1; cycle <= cyclesToRun; cycle++) {
            int seatsBefore = attraction.getServedSeatCount();
            boolean ran = attraction.runCycle();
            if (ran) {
                int seatsServed = attraction.getServedSeatCount() - seatsBefore;
                park.addServedSeats(seatsServed);      // synchronized: no update can be lost
            }
            pauseBetweenCycles();
        }

        ConsoleLogger.log("THREAD | " + threadName + " finished operating '" + attraction.getName()
                + "' with " + attraction.getServedSeatCount() + " seat(s) served");
    }

    /**
     * Pauses briefly between cycles so that the attractions overlap in time.
     *
     * <p>{@code Thread.sleep} can be interrupted, so it must be handled. The
     * interrupt flag is set again rather than swallowed, which is the correct way
     * to pass an interruption on to whoever is waiting for this task.</p>
     */
    private void pauseBetweenCycles() {
        try {
            Thread.sleep(PAUSE_BETWEEN_CYCLES_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            ConsoleLogger.warn("THREAD | " + Thread.currentThread().getName()
                    + " was interrupted while operating '" + attraction.getName() + "'");
        }
    }
}
