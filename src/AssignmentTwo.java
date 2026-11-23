import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * PROG2004 Assessment 2 - theme park attraction and visitor management system.
 *
 * <p>This class holds the {@code main} method, which creates the park's objects
 * and exercises their behaviour in a scripted simulation. Because the program has
 * no screen and no menus, the console output is the only window into the running
 * system, so every operation that changes something prints a clear message.</p>
 *
 * <p>The demonstration is divided into the eight parts of the assessment, each
 * marked by a comment block and a heading in the output:</p>
 * <ol>
 *   <li>the park's people;</li>
 *   <li>the park's attractions and their capabilities;</li>
 *   <li>the waiting line;</li>
 *   <li>the visit history;</li>
 *   <li>operating an attraction;</li>
 *   <li>managing the whole park;</li>
 *   <li>backing up and restoring the park;</li>
 *   <li>running the park concurrently.</li>
 * </ol>
 *
 * @author Boao Du
 * @version 1.0
 */
public class AssignmentTwo {

    /** The name of the backup file written in Part 7. */
    private static final String BACKUP_FILE = "park_backup.txt";

    /** The name of the deliberately corrupted file used in Part 7. */
    private static final String CORRUPT_FILE = "park_backup_corrupt.txt";

    /** The name of a file that is never created, used in Part 7. */
    private static final String MISSING_FILE = "park_backup_missing.txt";

    /**
     * Runs the whole demonstration.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        ConsoleLogger.plain("##############################################################");
        ConsoleLogger.plain("#  PROG2004 Object Oriented Programming - Assessment 2        #");
        ConsoleLogger.plain("#  Theme Park Attraction and Visitor Management System        #");
        ConsoleLogger.plain("#  Boao Du                                                    #");
        ConsoleLogger.plain("##############################################################");

        /*
         * The objects that later parts reuse are created in Part 1 and Part 2, so
         * the simulation reads like one day at the park rather than eight
         * unrelated programs.
         */
        Staff ava = new Staff("1001", "Ava Thompson", 34, "Ride Operator");
        Staff marcus = new Staff("1002", "Marcus Lee", 41, "Show Coordinator");
        Staff priya = new Staff("1003", "Priya Nair", 29);

        Visitor liam = new Visitor("2001", "Liam Chen", 25, TicketType.ADULT, true);
        Visitor sofia = new Visitor("2002", "Sofia Rossi", 31, TicketType.ADULT, false);
        Visitor noah = new Visitor("2003", "Noah Patel", 19, TicketType.CONCESSION, false);
        Visitor amelia = new Visitor("2004", "Amelia Wong", 42, TicketType.ADULT, true);
        Visitor liamJunior = new Visitor("2005", "Liam Chen", 12, TicketType.CHILD, false);
        Visitor ethan = new Visitor("2006", "Ethan Brooks", 8, TicketType.CHILD, true);

        Ride coaster = new Ride("3001", "Thunder Coaster", 4, 120);
        Show show = new Show("3002", "Wattle Forest Live", 30, 25, 6);
        Toilet toilet = new Toilet("4001", "Main Plaza, east side");

        // ==============================================================
        // PART 1 - Modelling the park's people
        // ==============================================================
        ConsoleLogger.section("PART 1 - Modelling the park's people");

        ConsoleLogger.log("three staff members and six visitors were created");
        ConsoleLogger.log("printing each object directly shows every detail (toString)");

        // System.out.println calls toString() automatically on any object.
        System.out.println(ava);
        System.out.println(marcus);
        System.out.println(priya);
        System.out.println(liam);
        System.out.println(sofia);
        System.out.println(noah);
        System.out.println(amelia);
        System.out.println(liamJunior);
        System.out.println(ethan);

        ConsoleLogger.log("Priya was created with the overloaded constructor, so she has the default role '"
                + priya.getRole() + "'");

        // Visitors can be ordered by age because Visitor implements Comparable.
        List<Visitor> arrivals = new ArrayList<>();
        arrivals.add(liam);
        arrivals.add(sofia);
        arrivals.add(noah);
        arrivals.add(amelia);
        arrivals.add(liamJunior);
        arrivals.add(ethan);

        ConsoleLogger.log("ordering the six visitors by age with Collections.sort (natural ordering)");
        Collections.sort(arrivals);
        int arrivalPosition = 1;
        for (Visitor visitor : arrivals) {
            ConsoleLogger.plain("           " + arrivalPosition++ + ". age " + visitor.getAge()
                    + " - " + visitor.getName() + " (id " + visitor.getId() + ")");
        }

        // An object can never be pushed into an invalid state: the constructor and
        // the setters both validate, and the id has no setter at all.
        ConsoleLogger.log("checking that invalid data is refused rather than stored");
        try {
            Visitor invalidId = new Visitor("20A1", "Broken Id", 20, TicketType.ADULT, false);
            ConsoleLogger.error("this should never be printed: " + invalidId);
        } catch (IllegalArgumentException e) {
            ConsoleLogger.log("a visitor with a non-numeric id was refused: " + e.getMessage());
        }
        try {
            new Staff("1004", "Unrealistic Age", 200, "Attendant");
        } catch (IllegalArgumentException e) {
            ConsoleLogger.log("a staff member aged 200 was refused: " + e.getMessage());
        }
        try {
            sofia.setAge(-3);
        } catch (IllegalArgumentException e) {
            ConsoleLogger.log("the setter refused an impossible age: " + e.getMessage()
                    + " (Sofia is still " + sofia.getAge() + ")");
        }

        // ==============================================================
        // PART 2 - Modelling the park's attractions
        // ==============================================================
        ConsoleLogger.section("PART 2 - Modelling the park's attractions");

        ConsoleLogger.log("one ride, one show and one toilet were created");
        ConsoleLogger.plain(coaster.toString());
        ConsoleLogger.plain(show.toString());
        ConsoleLogger.plain(toilet.toString());

        ConsoleLogger.log("the ride and the show share the whole attraction core; the toilet shares nothing with them");
        // Show is deliberately not Inspectable, so the following line would not compile:
        //   ava.performInspection(show, true, "...");
        // which is exactly why "inspectable" is a separate contract and not an
        // inherited attraction behaviour.

        ConsoleLogger.log("assigning and removing an operator");
        coaster.assignOperator(ava);
        ConsoleLogger.plain(coaster.toString());
        coaster.removeOperator();
        ConsoleLogger.plain(coaster.toString());
        coaster.assignOperator(ava);
        show.assignOperator(marcus);

        ConsoleLogger.log("one staff member inspects a ride and a toilet through the same Inspectable contract");
        ava.performInspection(coaster, true, "brake pads, harnesses and restraints checked");
        ava.performInspection(toilet, true, "cleaned and restocked");
        ava.performInspection(toilet, false, "hand dryer not working, maintenance requested");

        ConsoleLogger.plain(coaster.toString());
        ConsoleLogger.plain(toilet.toString());
        ConsoleLogger.log("Ava has now carried out " + ava.getInspectionsCarriedOut() + " inspection(s)");

        // ==============================================================
        // PART 3 - The waiting line
        // ==============================================================
        ConsoleLogger.section("PART 3 - The waiting line");

        ConsoleLogger.log("five visitors join the line at the coaster, in the order they arrived");
        coaster.joinWaitingLine(liam);
        coaster.joinWaitingLine(sofia);
        coaster.joinWaitingLine(noah);
        coaster.joinWaitingLine(amelia);
        coaster.joinWaitingLine(ethan);

        coaster.displayWaitingLine();

        ConsoleLogger.log("the visitor at the front of the line is served first");
        coaster.serveNextVisitor();
        ConsoleLogger.log("the line after one visitor left it");
        coaster.displayWaitingLine();

        // ==============================================================
        // PART 4 - The visit history
        // ==============================================================
        ConsoleLogger.section("PART 4 - The visit history");

        ConsoleLogger.log("recording the visitors the coaster has served");
        coaster.recordVisitorInHistory(liam);
        coaster.recordVisitorInHistory(sofia);
        coaster.recordVisitorInHistory(amelia);
        coaster.recordVisitorInHistory(liamJunior);
        coaster.recordVisitorInHistory(noah);

        ConsoleLogger.log("checking whether particular visitors appear in the history");
        coaster.hasServed(sofia);
        coaster.hasServed(ethan);

        // A different object with the same id is the same person, because
        // Visitor.equals compares the identifier only.
        Visitor sameSofiaDifferentObject = new Visitor("2002", "Sofia Rossi", 31, TicketType.ADULT, false);
        ConsoleLogger.log("a newly built visitor object for id 2002 is recognised as Sofia, who is already in the history");
        coaster.hasServed(sameSofiaDifferentObject);

        coaster.reportHistorySize();
        coaster.displayVisitHistory();
        coaster.displayHistoryOrderedByAge();
        coaster.displayHistoryOrderedByNameThenTicket();

        // ==============================================================
        // PART 5 - Operating an attraction
        // ==============================================================
        ConsoleLogger.section("PART 5 - Operating an attraction");

        ConsoleLogger.log("--- state of the coaster before any cycle ---");
        coaster.reportHistorySize();
        coaster.displayWaitingLine();

        ConsoleLogger.log("a ride refuses to run when it has no operator");
        coaster.removeOperator();
        coaster.runCycle();
        coaster.assignOperator(ava);

        ConsoleLogger.log("the coaster has four seats per cycle; Liam joins the four already waiting");
        coaster.joinWaitingLine(liam);
        coaster.displayWaitingLine();

        ConsoleLogger.log("cycle 1 takes four visitors from the front of the line");
        coaster.runCycle();
        ConsoleLogger.log("cycle 2 takes the last visitor");
        coaster.runCycle();

        ConsoleLogger.log("cycle 3 is refused because the line is now empty");
        coaster.runCycle();

        ConsoleLogger.log("a ride also refuses to run while a technical inspection is underway");
        coaster.joinWaitingLine(noah);
        coaster.closeForInspection();
        ConsoleLogger.log("the ride is closed, status: " + coaster.getUsageStatus());
        coaster.runCycle();
        ConsoleLogger.log("the inspection finishes and the ride is reopened");
        coaster.openForUse();
        ConsoleLogger.log("status after the inspection: " + coaster.getUsageStatus());
        coaster.runCycle();

        ConsoleLogger.log("--- state of the coaster after the cycles ---");
        coaster.reportHistorySize();
        coaster.displayWaitingLine();

        ConsoleLogger.log("a show runs even when nobody is waiting: an empty performance still counts as a cycle");
        ConsoleLogger.log("--- state of the show before any cycle ---");
        show.reportHistorySize();

        ConsoleLogger.log("cycle 1: the house is empty but the performance goes ahead");
        show.runCycle();

        ConsoleLogger.log("three visitors join the line for the next performance");
        show.joinWaitingLine(liam);
        show.joinWaitingLine(sofia);
        show.joinWaitingLine(noah);
        ConsoleLogger.log("cycle 2 admits all three of them");
        show.runCycle();
        ConsoleLogger.log("cycle 3: the house is empty again, and the show still runs");
        show.runCycle();

        ConsoleLogger.log("--- state of the show after the cycles ---");
        show.reportHistorySize();
        show.displayVisitHistory();

        // ==============================================================
        // PART 6 - Managing the park
        // ==============================================================
        ConsoleLogger.section("PART 6 - Managing the park");

        ThemePark park = new ThemePark("Sunrise Adventure Park");

        Ride carousel = new Ride("3003", "Sunset Carousel", 6, 100);
        Show parade = new Show("3004", "Lantern Parade", 40, 30, 12);

        park.registerAttraction(coaster);
        park.registerAttraction(show);
        park.registerAttraction(carousel);
        park.registerAttraction(parade);

        ConsoleLogger.log("a duplicate identifier is refused, because the map is keyed by it");
        park.registerAttraction(new Ride("3001", "Impostor Coaster", 4, 120));

        ConsoleLogger.log("looking an attraction up directly by its identifier");
        park.findAttraction("3004");
        park.findAttraction("9999");

        ConsoleLogger.log("the carousel serves three visitors, one of whom has already been on the coaster");
        carousel.assignOperator(priya);
        carousel.joinWaitingLine(liam);
        carousel.joinWaitingLine(sofia);
        carousel.joinWaitingLine(ethan);
        carousel.runCycle();

        park.reportSeatCounts();

        ConsoleLogger.log("counting the distinct visitors: the same person attending twice counts once");
        int distinctVisitors = park.countDistinctVisitors();
        ConsoleLogger.log("Sunrise Adventure Park admitted " + distinctVisitors + " distinct visitor(s) today");

        // ==============================================================
        // PART 7 - Backing up and restoring the park
        // ==============================================================
        ConsoleLogger.section("PART 7 - Backing up and restoring the park");

        ConsoleLogger.log("a few visitors are still waiting when the backup is taken");
        coaster.joinWaitingLine(amelia);
        show.joinWaitingLine(ethan);
        parade.joinWaitingLine(liam);

        ParkStorage storage = new ParkStorage();

        ConsoleLogger.log("saving the whole park to one text file");
        boolean saved = storage.save(park, BACKUP_FILE);
        if (saved) {
            ConsoleLogger.log("the backup was written to '" + BACKUP_FILE + "'");
        } else {
            ConsoleLogger.error("the backup could not be written");
        }

        ConsoleLogger.log("restoring that file into a completely fresh park");
        ThemePark restoredPark = storage.load(BACKUP_FILE);
        compareParks(park, restoredPark);

        ConsoleLogger.log("now checking that a damaged file is survived");
        writeCorruptFile(CORRUPT_FILE);
        ThemePark parkFromCorruptFile = storage.load(CORRUPT_FILE);
        if (parkFromCorruptFile != null) {
            ConsoleLogger.log("the readable part of the damaged file was restored into '"
                    + parkFromCorruptFile.getName() + "' with "
                    + parkFromCorruptFile.getAttractionCount() + " attraction(s)");
            parkFromCorruptFile.reportSeatCounts();
        } else {
            ConsoleLogger.error("nothing could be restored from the damaged file");
        }

        ConsoleLogger.log("and finally that a missing file is reported instead of crashing");
        ThemePark parkFromMissingFile = storage.load(MISSING_FILE);
        if (parkFromMissingFile == null) {
            ConsoleLogger.log("the missing file was handled gracefully and the program is still running");
        }

        // ==============================================================
        // PART 8 - Running the park concurrently
        // ==============================================================
        ConsoleLogger.section("PART 8 - Running the park concurrently");

        ThemePark concurrentPark = new ThemePark("Concurrency Demonstration Park");

        Ride skyDrop = new Ride("3101", "Sky Drop", 3, 140);
        Show duskParade = new Show("3102", "Dusk Parade", 5, 20, 12);
        concurrentPark.registerAttraction(skyDrop);
        concurrentPark.registerAttraction(duskParade);

        skyDrop.assignOperator(ava);
        duskParade.assignOperator(marcus);

        ConsoleLogger.log("both attractions open with six visitors waiting each");
        List<Visitor> everyone = new ArrayList<>();
        everyone.add(liam);
        everyone.add(sofia);
        everyone.add(noah);
        everyone.add(amelia);
        everyone.add(liamJunior);
        everyone.add(ethan);
        for (Visitor visitor : everyone) {
            skyDrop.joinWaitingLine(visitor);
            duskParade.joinWaitingLine(visitor);
        }

        ConsoleLogger.log("two tasks are handed to a pool of two worker threads, so both attractions run at once");
        ExecutorService pool = Executors.newFixedThreadPool(2);
        pool.execute(new AttractionRunner(skyDrop, concurrentPark, 4));
        pool.execute(new AttractionRunner(duskParade, concurrentPark, 4));
        pool.shutdown();                        // no more tasks will be accepted

        try {
            boolean finished = pool.awaitTermination(30, TimeUnit.SECONDS);
            if (finished) {
                ConsoleLogger.log("every attraction has finished running");
            } else {
                ConsoleLogger.warn("the attractions did not finish within 30 seconds");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();  // pass the interruption on
            ConsoleLogger.error("the main thread was interrupted while waiting for the attractions");
        }

        int parkWideTotal = concurrentPark.getServedSeatsParkWide();
        int seatsFromHistories = concurrentPark.calculateSeatsFromHistories();
        ConsoleLogger.log("final park-wide total of visitors served: " + parkWideTotal);
        ConsoleLogger.log("total calculated independently from the histories: " + seatsFromHistories);
        if (parkWideTotal == seatsFromHistories) {
            ConsoleLogger.log("the two totals agree, so no update to the shared value was lost");
        } else {
            ConsoleLogger.error("the totals disagree: an update to the shared value was lost");
        }
        ConsoleLogger.plain(skyDrop.toString());
        ConsoleLogger.plain(duskParade.toString());

        ConsoleLogger.plain("");
        ConsoleLogger.plain("##############################################################");
        ConsoleLogger.plain("#  End of the simulation.                                     #");
        ConsoleLogger.plain("##############################################################");
    }

    /**
     * Compares an original park with a restored one and reports every difference.
     *
     * <p>This is the check the brief asks for: the attractions, their operators,
     * and the number and details of the visitors in each queue and history must
     * all match.</p>
     *
     * @param original the park that was saved
     * @param restored the park that was loaded back, may be null
     */
    private static void compareParks(ThemePark original, ThemePark restored) {
        if (restored == null) {
            ConsoleLogger.error("COMPARE | nothing was restored, so the comparison cannot be made");
            return;
        }

        ConsoleLogger.log("COMPARE | original park has " + original.getAttractionCount()
                + " attraction(s); restored park has " + restored.getAttractionCount());
        if (original.getAttractionCount() == restored.getAttractionCount()) {
            ConsoleLogger.log("COMPARE | the number of attractions matches");
        } else {
            ConsoleLogger.error("COMPARE | the number of attractions does not match");
        }

        for (Attraction expected : original.getAttractions()) {
            Attraction actual = restored.findAttraction(expected.getId());
            if (actual == null) {
                ConsoleLogger.error("COMPARE | " + expected.getKind() + " " + expected.getId()
                        + " is missing from the restored park");
                continue;
            }

            List<String> problems = new ArrayList<>();
            if (!expected.getKind().equals(actual.getKind())) {
                problems.add("kind " + expected.getKind() + " != " + actual.getKind());
            }
            if (!expected.getName().equals(actual.getName())) {
                problems.add("name " + expected.getName() + " != " + actual.getName());
            }
            if (expected.getSeatsPerCycle() != actual.getSeatsPerCycle()) {
                problems.add("seats per cycle " + expected.getSeatsPerCycle() + " != " + actual.getSeatsPerCycle());
            }
            if (expected.getCyclesRun() != actual.getCyclesRun()) {
                problems.add("cycles " + expected.getCyclesRun() + " != " + actual.getCyclesRun());
            }
            String expectedOperator = expected.hasOperator() ? expected.getOperator().getId() : "none";
            String actualOperator = actual.hasOperator() ? actual.getOperator().getId() : "none";
            if (!expectedOperator.equals(actualOperator)) {
                problems.add("operator " + expectedOperator + " != " + actualOperator);
            }
            List<String> expectedQueue = visitorIds(expected.getWaitingLineSnapshot());
            List<String> actualQueue = visitorIds(actual.getWaitingLineSnapshot());
            if (!expectedQueue.equals(actualQueue)) {
                problems.add("queue " + expectedQueue + " != " + actualQueue);
            }
            List<String> expectedHistory = visitorIds(expected.getVisitHistory());
            List<String> actualHistory = visitorIds(actual.getVisitHistory());
            if (!expectedHistory.equals(actualHistory)) {
                problems.add("history " + expectedHistory + " != " + actualHistory);
            }

            if (problems.isEmpty()) {
                ConsoleLogger.log("COMPARE | " + expected.getKind() + " '" + expected.getName() + "' (id "
                        + expected.getId() + ") matches: " + expectedQueue.size() + " waiting, "
                        + expectedHistory.size() + " seat(s) in the history");
            } else {
                for (String problem : problems) {
                    ConsoleLogger.error("COMPARE | " + expected.getKind() + " " + expected.getId()
                            + " differs in " + problem);
                }
            }
        }
    }

    /**
     * Turns a list of visitors into the list of their identifiers, so that two
     * visits lists can be compared by their order as well as their contents.
     *
     * @param visitors the visitors to convert
     * @return the identifiers, in the same order
     */
    private static List<String> visitorIds(List<Visitor> visitors) {
        List<String> ids = new ArrayList<>();
        for (Visitor visitor : visitors) {
            ids.add(visitor.getId());
        }
        return ids;
    }

    /**
     * Writes a deliberately damaged backup file, so that the restore code can be
     * shown coping with lines that are not in the expected format.
     *
     * <p>The file contains one good attraction, plus: a ride whose cycle count is
     * not a number, a show record that stops early, two visitor records with
     * invalid values, a visitor record that refers to an attraction that does not
     * exist, and a line that is not a record at all.</p>
     *
     * @param fileName the file to write
     */
    private static void writeCorruptFile(String fileName) {
        ConsoleLogger.log("creating a damaged backup file '" + fileName + "' on purpose");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("PARK|Damaged Park");
            writer.newLine();
            writer.write("STAFF|1001|Ava Thompson|34|Ride Operator");
            writer.newLine();
            writer.write("ATTRACTION|Ride|3001|Broken Coaster|4|not-a-number|120|1001");
            writer.newLine();
            writer.write("ATTRACTION|Show|3002");
            writer.newLine();
            writer.write("ATTRACTION|Ride|3003|Good Coaster|4|1|120|1001");
            writer.newLine();
            writer.write("VISITOR|3003|QUEUE|2001|Liam Chen|25|ADULT|true");
            writer.newLine();
            writer.write("VISITOR|9999|QUEUE|2002|Sofia Rossi|31|ADULT|false");
            writer.newLine();
            writer.write("VISITOR|3003|QUEUE|2003|Noah Patel|nineteen|CONCESSION|false");
            writer.newLine();
            writer.write("this line is not a record at all");
            writer.newLine();
        } catch (IOException e) {
            ConsoleLogger.error("the damaged file could not be created: " + e.getMessage());
        }
    }
}
