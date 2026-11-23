/**
 * Signals that one line of a park backup file could not be understood.
 *
 * <p>It is a <b>checked</b> exception, so the compiler forces the reading code to
 * decide what to do about it. That is deliberate: a single malformed line must
 * not silently produce a half-built object, and it must not crash the program
 * either. The reader catches this exception, reports which line was skipped and
 * why, and carries on with the rest of the file - so one bad line costs one
 * record, not the whole park.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public class ParkDataException extends Exception {

    /** The version number used if this exception is ever serialised. */
    private static final long serialVersionUID = 1L;

    /** The number of the line in the file that could not be read. */
    private final int lineNumber;

    /**
     * Creates the exception.
     *
     * @param lineNumber the line number in the file, starting at 1
     * @param message    a description of what was wrong with the line
     */
    public ParkDataException(int lineNumber, String message) {
        super("line " + lineNumber + ": " + message);
        this.lineNumber = lineNumber;
    }

    /**
     * Returns the number of the line that could not be read.
     *
     * @return the line number, starting at 1
     */
    public int getLineNumber() {
        return lineNumber;
    }
}
