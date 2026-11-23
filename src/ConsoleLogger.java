/**
 * The single channel through which the simulation writes to the console.
 *
 * <p>The program has no user interface, so console output is the only way to see
 * what the system is doing. All messages therefore go through this class, which
 * gives three benefits:</p>
 * <ol>
 *   <li>every message has a consistent prefix and indentation;</li>
 *   <li>the output format can be changed in one place;</li>
 *   <li>the write methods are {@code synchronized}, so when several attractions
 *       run in their own threads (Part 8) two messages can never be mixed
 *       together on one line.</li>
 * </ol>
 *
 * @author Boao Du
 * @version 1.0
 */
public final class ConsoleLogger {

    /** Prefix used for a normal, successful operation. */
    private static final String INFO_PREFIX = "  [INFO ] ";

    /** Prefix used for an operation that was correctly refused. */
    private static final String WARN_PREFIX = "  [WARN ] ";

    /** Prefix used for a genuine failure, such as an unreadable file. */
    private static final String ERROR_PREFIX = "  [ERROR] ";

    /**
     * Private constructor - prevents instantiation of this utility class.
     */
    private ConsoleLogger() {
        // no instance state, nothing to initialise
    }

    /**
     * Writes a section heading so that the eight parts of the demonstration can
     * be told apart in the console output.
     *
     * @param title the heading text
     */
    public static synchronized void section(String title) {
        System.out.println();
        System.out.println("==============================================================");
        System.out.println("  " + title);
        System.out.println("==============================================================");
    }

    /**
     * Writes an informative message about something that succeeded.
     *
     * @param message the message to write
     */
    public static synchronized void log(String message) {
        System.out.println(INFO_PREFIX + message);
    }

    /**
     * Writes a message about an operation that was refused, or an invalid
     * request that was rejected. Nothing has been changed when this is printed.
     *
     * @param message the message to write
     */
    public static synchronized void warn(String message) {
        System.out.println(WARN_PREFIX + message);
    }

    /**
     * Writes a message about a genuine failure, such as a missing file.
     *
     * @param message the message to write
     */
    public static synchronized void error(String message) {
        System.out.println(ERROR_PREFIX + message);
    }

    /**
     * Writes a plain line with no prefix, used for tables and listings.
     *
     * @param message the message to write
     */
    public static synchronized void plain(String message) {
        System.out.println(message);
    }
}
