import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Saves a park to a text file and reads it back again.
 *
 * <p>This class is kept separate from {@link ThemePark} on purpose. Running the
 * park and storing the park are two different jobs, and keeping them apart means
 * the park class stays focused on its own behaviour while all of the
 * file-handling detail - formats, exceptions, closing files - lives in one place
 * that can be tested and changed on its own.</p>
 *
 * <h2>File format</h2>
 * <p>One record per line, values separated by a vertical bar. A bar is used as
 * the delimiter rather than a comma because a comma is common in English text,
 * whereas a bar is not, so a name such as "Chen, Liam" can never be mistaken for
 * the end of a value.</p>
 *
 * <pre>
 * PARK|Sunrise Adventure Park
 * STAFF|1001|Ava Thompson|34|Ride Operator
 * ATTRACTION|Ride|R001|Thunder Coaster|4|3|120|1001
 * ATTRACTION|Show|S001|Wattle Forest Live|30|2|25|6|1002
 * VISITOR|R001|QUEUE|2003|Noah Patel|19|CONCESSION|false
 * VISITOR|R001|HISTORY|2001|Liam Chen|25|ADULT|true
 * </pre>
 *
 * <p>The first field is always the record type, so a line can be understood
 * without relying on its position in the file. All staff and all attractions are
 * written before any visitor, and the reader treats a visitor line as referring
 * to an attraction that has already been read.</p>
 *
 * <h2>Failure handling</h2>
 * <ul>
 *   <li><b>Missing or unreadable file:</b> reported clearly, and the method
 *       returns {@code null} rather than throwing at the caller.</li>
 *   <li><b>Malformed line:</b> reported with its line number and skipped; the
 *       rest of the park is still restored (a checked
 *       {@link ParkDataException} carries the detail).</li>
 *   <li><b>Closing the file:</b> both methods use try-with-resources, so the
 *       reader or writer is closed whether the work succeeded, failed, or threw
 *       part-way through.</li>
 * </ul>
 *
 * @author Boao Du
 * @version 1.0
 */
public class ParkStorage {

    /** The delimiter placed between the values of one record. */
    private static final String DELIMITER = "|";

    /** The record type written as the first value of a park record. */
    private static final String PARK_RECORD = "PARK";

    /** The record type written as the first value of a staff record. */
    private static final String STAFF_RECORD = "STAFF";

    /** The record type written as the first value of an attraction record. */
    private static final String ATTRACTION_RECORD = "ATTRACTION";

    /** The record type written as the first value of a visitor record. */
    private static final String VISITOR_RECORD = "VISITOR";

    /** The name used when the saved list of visitors still waiting. */
    private static final String QUEUE_LIST = "QUEUE";

    /** The name used when the saved list of visitors already served. */
    private static final String HISTORY_LIST = "HISTORY";

    /**
     * Saves the whole park to a text file.
     *
     * <p>The file is written from scratch each time, and is closed by
     * try-with-resources whatever happens.</p>
     *
     * @param park     the park to save, must not be null
     * @param fileName the name of the file to write
     * @return {@code true} if the park was saved, {@code false} if it was not
     */
    public boolean save(ThemePark park, String fileName) {
        if (park == null) {
            ConsoleLogger.error("BACKUP | there is no park to save");
            return false;
        }
        if (fileName == null || fileName.trim().isEmpty()) {
            ConsoleLogger.error("BACKUP | no file name was supplied");
            return false;
        }

        ConsoleLogger.log("BACKUP | saving '" + park.getName() + "' to " + fileName);

        // try-with-resources closes the writer automatically, even on failure.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            int recordCount = 0;

            writeLine(writer, PARK_RECORD + DELIMITER + park.getName());
            recordCount++;

            // Every operator is saved once, even if they run more than one attraction.
            Set<Staff> operators = new LinkedHashSet<>();
            for (Attraction attraction : park.getAttractions()) {
                if (attraction.hasOperator()) {
                    operators.add(attraction.getOperator());
                }
            }
            for (Staff staff : operators) {
                writeLine(writer, STAFF_RECORD + DELIMITER + staff.getId() + DELIMITER + staff.getName()
                        + DELIMITER + staff.getAge() + DELIMITER + staff.getRole());
                recordCount++;
            }

            // The attractions themselves, with the identifier of their operator.
            for (Attraction attraction : park.getAttractions()) {
                String operatorId = attraction.hasOperator() ? attraction.getOperator().getId() : "";
                String record;
                if (attraction instanceof Ride) {
                    Ride ride = (Ride) attraction;
                    record = ATTRACTION_RECORD + DELIMITER + ride.getKind() + DELIMITER + ride.getId()
                            + DELIMITER + ride.getName() + DELIMITER + ride.getSeatsPerCycle()
                            + DELIMITER + ride.getCyclesRun() + DELIMITER + ride.getMinimumHeightCm()
                            + DELIMITER + operatorId;
                } else if (attraction instanceof Show) {
                    Show show = (Show) attraction;
                    record = ATTRACTION_RECORD + DELIMITER + show.getKind() + DELIMITER + show.getId()
                            + DELIMITER + show.getName() + DELIMITER + show.getSeatsPerCycle()
                            + DELIMITER + show.getCyclesRun() + DELIMITER + show.getDurationMinutes()
                            + DELIMITER + show.getPerformerCount() + DELIMITER + operatorId;
                } else {
                    ConsoleLogger.warn("BACKUP | " + attraction.getKind()
                            + " '" + attraction.getName() + "' has an unknown kind and was not saved");
                    continue;
                }
                writeLine(writer, record);
                recordCount++;
            }

            // Who is waiting and who has been served, for each attraction.
            for (Attraction attraction : park.getAttractions()) {
                List<Visitor> waiting = attraction.getWaitingLineSnapshot();
                for (Visitor visitor : waiting) {
                    writeLine(writer, visitorRecord(attraction.getId(), QUEUE_LIST, visitor));
                    recordCount++;
                }
                List<Visitor> served = attraction.getVisitHistory();
                for (Visitor visitor : served) {
                    writeLine(writer, visitorRecord(attraction.getId(), HISTORY_LIST, visitor));
                    recordCount++;
                }
            }

            ConsoleLogger.log("BACKUP | saved " + recordCount + " record(s) for "
                    + park.getAttractions().size() + " attraction(s) to " + fileName);
            return true;
        } catch (IOException e) {
            ConsoleLogger.error("BACKUP | the park could not be saved to " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads a park back from a text file.
     *
     * @param fileName the name of the file to read
     * @return the restored park, or {@code null} if the file was missing or could
     *         not be opened at all
     */
    public ThemePark load(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            ConsoleLogger.error("RESTORE | no file name was supplied");
            return null;
        }

        File file = new File(fileName);
        if (!file.exists()) {
            ConsoleLogger.error("RESTORE | the file " + fileName
                    + " does not exist, so there is nothing to restore");
            return null;
        }
        if (!file.isFile()) {
            ConsoleLogger.error("RESTORE | " + fileName + " is not a file, so it cannot be read");
            return null;
        }
        if (!file.canRead()) {
            ConsoleLogger.error("RESTORE | the file " + fileName
                    + " cannot be read; check the file permissions");
            return null;
        }

        ConsoleLogger.log("RESTORE | reading " + fileName);

        String parkName = "Restored Park";
        boolean parkRecordSeen = false;
        Map<String, Staff> staffById = new LinkedHashMap<>();
        Map<String, Attraction> attractionsById = new LinkedHashMap<>();
        Map<String, String> operatorIdsByAttraction = new LinkedHashMap<>();
        // Visitor lines are applied after every attraction is known, so the order
        // of the records in the file can never matter.
        Map<Integer, String> visitorLines = new LinkedHashMap<>();

        int lineNumber = 0;
        int skippedRecords = 0;

        // try-with-resources closes the reader automatically, even on failure.
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;                       // blank lines and comments are fine
                }
                try {
                    String[] values = split(trimmed);
                    String recordType = values[0];
                    if (PARK_RECORD.equals(recordType)) {
                        requireValueCount(values, 2, PARK_RECORD, lineNumber);
                        parkName = values[1];
                        parkRecordSeen = true;
                    } else if (STAFF_RECORD.equals(recordType)) {
                        Staff staff = readStaff(values, lineNumber);
                        staffById.put(staff.getId(), staff);
                    } else if (ATTRACTION_RECORD.equals(recordType)) {
                        Attraction attraction = readAttraction(values, staffById, operatorIdsByAttraction,
                                lineNumber);
                        attractionsById.put(attraction.getId(), attraction);
                    } else if (VISITOR_RECORD.equals(recordType)) {
                        visitorLines.put(lineNumber, trimmed);
                    } else {
                        throw new ParkDataException(lineNumber, "unknown record type '" + recordType + "'");
                    }
                } catch (ParkDataException e) {
                    skippedRecords++;
                    ConsoleLogger.error("RESTORE | skipped " + e.getMessage());
                } catch (RuntimeException e) {
                    // For example an invalid age or a blank name caught by Validation.
                    skippedRecords++;
                    ConsoleLogger.error("RESTORE | skipped line " + lineNumber + ": " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            ConsoleLogger.error("RESTORE | the file " + fileName + " disappeared before it could be opened");
            return null;
        } catch (IOException e) {
            ConsoleLogger.error("RESTORE | the file " + fileName
                    + " could not be read completely: " + e.getMessage());
            // Carry on with whatever was read before the failure.
        }

        if (!parkRecordSeen) {
            ConsoleLogger.warn("RESTORE | the file has no " + PARK_RECORD
                    + " record; the default park name was used");
        }

        ThemePark park = new ThemePark(parkName);
        for (Attraction attraction : attractionsById.values()) {
            park.registerAttraction(attraction);
        }

        // Operators are attached only once every attraction is registered, so the
        // messages in the console read in the order a human would expect.
        for (Map.Entry<String, String> entry : operatorIdsByAttraction.entrySet()) {
            Attraction attraction = attractionsById.get(entry.getKey());
            Staff operator = staffById.get(entry.getValue());
            if (attraction != null && operator != null) {
                attraction.assignOperator(operator);
            }
        }

        for (Map.Entry<Integer, String> entry : visitorLines.entrySet()) {
            int entryLineNumber = entry.getKey();
            try {
                applyVisitorRecord(entry.getValue(), attractionsById, entryLineNumber);
            } catch (ParkDataException e) {
                skippedRecords++;
                ConsoleLogger.error("RESTORE | skipped " + e.getMessage());
            } catch (RuntimeException e) {
                skippedRecords++;
                ConsoleLogger.error("RESTORE | skipped line " + entryLineNumber + ": " + e.getMessage());
            }
        }

        ConsoleLogger.log("RESTORE | restored " + park.getAttractionCount() + " attraction(s) for '"
                + park.getName() + "' from " + fileName + " with "
                + (skippedRecords == 0 ? "no problems" : skippedRecords + " skipped record(s)"));

        for (Attraction attraction : park.getAttractions()) {
            ConsoleLogger.plain("           " + attraction.getKind() + " '" + attraction.getName()
                    + "': " + attraction.getWaitingCount() + " waiting, "
                    + attraction.getServedSeatCount() + " seat(s) in the history, "
                    + attraction.getCyclesRun() + " cycle(s)");
        }
        return park;
    }

    // ------------------------------------------------------------------
    // Writing helpers
    // ------------------------------------------------------------------

    /**
     * Writes one record and ends the line.
     *
     * @param writer the writer to use
     * @param record the record to write
     * @throws IOException if the write fails
     */
    private void writeLine(BufferedWriter writer, String record) throws IOException {
        writer.write(record);
        writer.newLine();
    }

    /**
     * Builds one visitor record.
     *
     * @param attractionId the attraction the visitor belongs to
     * @param listName     {@code QUEUE} or {@code HISTORY}
     * @param visitor      the visitor to write
     * @return the record, without a line ending
     */
    private String visitorRecord(String attractionId, String listName, Visitor visitor) {
        return VISITOR_RECORD + DELIMITER + attractionId + DELIMITER + listName + DELIMITER
                + visitor.getId() + DELIMITER + visitor.getName() + DELIMITER + visitor.getAge()
                + DELIMITER + visitor.getTicketType().name() + DELIMITER + visitor.hasFastPass();
    }

    // ------------------------------------------------------------------
    // Reading helpers
    // ------------------------------------------------------------------

    /**
     * Splits one line into its values.
     *
     * @param line the line to split
     * @return the values of the record, in order
     */
    private String[] split(String line) {
        String[] values = line.split("\\" + DELIMITER, -1);
        for (int i = 0; i < values.length; i++) {
            values[i] = values[i].trim();
        }
        return values;
    }

    /**
     * Checks that a record has the expected number of values.
     *
     * @param values      the values of the record
     * @param expected    how many values it must have
     * @param recordType  the type of record being read
     * @param lineNumber  the line the record came from
     * @throws ParkDataException if the count is wrong
     */
    private void requireValueCount(String[] values, int expected, String recordType, int lineNumber)
            throws ParkDataException {
        if (values.length != expected) {
            throw new ParkDataException(lineNumber, recordType + " record needs " + expected
                    + " value(s) but has " + values.length);
        }
    }

    /**
     * Reads one staff record.
     *
     * @param values     the values of the record
     * @param lineNumber the line the record came from
     * @return the staff member described by the record
     * @throws ParkDataException if the record is malformed
     */
    private Staff readStaff(String[] values, int lineNumber) throws ParkDataException {
        requireValueCount(values, 5, STAFF_RECORD, lineNumber);
        try {
            return new Staff(values[1], values[2], parseInt(values[3], "age", lineNumber), values[4]);
        } catch (IllegalArgumentException e) {
            throw new ParkDataException(lineNumber, "staff record is invalid: " + e.getMessage());
        }
    }

    /**
     * Reads one attraction record, rebuilding either a ride or a show.
     *
     * @param values          the values of the record
     * @param staffById       the staff already read, used to check the operator
     * @param operatorIds     receives the identifier of the operator for this
     *                        attraction, to be attached after registration
     * @param lineNumber      the line the record came from
     * @return the attraction described by the record
     * @throws ParkDataException if the record is malformed
     */
    private Attraction readAttraction(String[] values, Map<String, Staff> staffById,
                                      Map<String, String> operatorIds, int lineNumber)
            throws ParkDataException {
        if (values.length < 2) {
            throw new ParkDataException(lineNumber, ATTRACTION_RECORD + " record has no kind");
        }
        String kind = values[1];
        Attraction attraction;
        try {
            if ("Ride".equalsIgnoreCase(kind)) {
                requireValueCount(values, 8, "Ride", lineNumber);
                attraction = new Ride(values[2], values[3],
                        parseInt(values[4], "seats per cycle", lineNumber),
                        parseInt(values[6], "minimum height", lineNumber));
            } else if ("Show".equalsIgnoreCase(kind)) {
                requireValueCount(values, 9, "Show", lineNumber);
                attraction = new Show(values[2], values[3],
                        parseInt(values[4], "seats per cycle", lineNumber),
                        parseInt(values[6], "duration", lineNumber),
                        parseInt(values[7], "performer count", lineNumber));
            } else {
                throw new ParkDataException(lineNumber, "unknown attraction kind '" + kind + "'");
            }
        } catch (IllegalArgumentException e) {
            throw new ParkDataException(lineNumber, "attraction record is invalid: " + e.getMessage());
        }

        attraction.restoreCyclesRun(parseInt(values[5], "cycle count", lineNumber));

        String operatorId = values[values.length - 1];
        if (!operatorId.isEmpty()) {
            if (!staffById.containsKey(operatorId)) {
                throw new ParkDataException(lineNumber, "attraction refers to unknown operator id '"
                        + operatorId + "'");
            }
            operatorIds.put(attraction.getId(), operatorId);
        }
        return attraction;
    }

    /**
     * Applies one visitor record to the attraction it belongs to.
     *
     * @param line               the record
     * @param attractionsById    the attractions already read
     * @param lineNumber         the line the record came from
     * @throws ParkDataException if the record is malformed
     */
    private void applyVisitorRecord(String line, Map<String, Attraction> attractionsById, int lineNumber)
            throws ParkDataException {
        String[] values = split(line);
        requireValueCount(values, 8, VISITOR_RECORD, lineNumber);

        Attraction attraction = attractionsById.get(values[1]);
        if (attraction == null) {
            throw new ParkDataException(lineNumber, "visitor refers to unknown attraction id '"
                    + values[1] + "'");
        }

        Visitor visitor;
        try {
            visitor = new Visitor(values[3], values[4], parseInt(values[5], "age", lineNumber),
                    parseTicketType(values[6], lineNumber),
                    parseBoolean(values[7], "fast pass", lineNumber));
        } catch (IllegalArgumentException e) {
            throw new ParkDataException(lineNumber, "visitor record is invalid: " + e.getMessage());
        }

        if (QUEUE_LIST.equalsIgnoreCase(values[2])) {
            attraction.joinWaitingLine(visitor);        // keeps the queue order of the file
        } else if (HISTORY_LIST.equalsIgnoreCase(values[2])) {
            attraction.recordVisitorInHistory(visitor);
        } else {
            throw new ParkDataException(lineNumber, "unknown visitor list '" + values[2]
                    + "'; expected " + QUEUE_LIST + " or " + HISTORY_LIST);
        }
    }

    /**
     * Parses a whole number from a record, reporting a helpful message if it is
     * not one.
     *
     * @param text       the text to parse
     * @param fieldName  the name of the field, for the message
     * @param lineNumber the line the value came from
     * @return the parsed number
     * @throws ParkDataException if the text is not a whole number
     */
    private int parseInt(String text, String fieldName, int lineNumber) throws ParkDataException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ParkDataException(lineNumber, fieldName + " is not a whole number: '" + text + "'");
        }
    }

    /**
     * Parses {@code true} or {@code false} from a record.
     *
     * @param text       the text to parse
     * @param fieldName  the name of the field, for the message
     * @param lineNumber the line the value came from
     * @return the parsed value
     * @throws ParkDataException if the text is neither {@code true} nor {@code false}
     */
    private boolean parseBoolean(String text, String fieldName, int lineNumber) throws ParkDataException {
        if ("true".equalsIgnoreCase(text)) {
            return true;
        }
        if ("false".equalsIgnoreCase(text)) {
            return false;
        }
        throw new ParkDataException(lineNumber, fieldName + " must be true or false but was '" + text + "'");
    }

    /**
     * Parses a ticket type from a record.
     *
     * @param text       the text to parse
     * @param lineNumber the line the value came from
     * @return the ticket type
     * @throws ParkDataException if the text is not a known ticket type
     */
    private TicketType parseTicketType(String text, int lineNumber) throws ParkDataException {
        try {
            return TicketType.valueOf(text.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ParkDataException(lineNumber, "unknown ticket type '" + text + "'");
        }
    }
}
