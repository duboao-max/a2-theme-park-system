/**
 * A member of the park's staff.
 *
 * <p>A staff member extends {@link Person} and adds the information that is
 * specific to their role: their job title, and a count of how many inspections
 * they have carried out during the day.</p>
 *
 * <p><b>Part 2 design point:</b> staff can inspect anything that honours the
 * {@link Inspectable} contract - a ride or a toilet - through one method,
 * {@link #performInspection(Inspectable, boolean, String)}. The staff class does
 * not know, and does not need to know, which concrete class it has been handed.
 * That is polymorphism through an interface.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public class Staff extends Person {

    /** The default job title used when a caller does not supply one. */
    public static final String DEFAULT_ROLE = "Attraction Attendant";

    /** The job title of this staff member, for example "Ride Operator". */
    private String role;

    /** How many inspections this staff member has carried out today. */
    private int inspectionsCarriedOut;

    /**
     * Creates a staff member with a specific job title.
     *
     * @param id   the staff identifier, digits only
     * @param name the full name of the staff member
     * @param age  the age of the staff member in whole years
     * @param role the job title, must not be blank
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);                       // initialise the inherited state first
        this.role = Validation.requireText(role, "Role");
    }

    /**
     * Creates a staff member with the default job title.
     *
     * <p>This is an overloaded constructor. Offering a second way of building an
     * object is worthwhile here because most newly hired attendants do not have
     * a specialised title yet, so the caller does not have to repeat the same
     * default string. The overload delegates to the main constructor with
     * {@code this(...)}, so the validation rules are never bypassed.</p>
     *
     * @param id   the staff identifier, digits only
     * @param name the full name of the staff member
     * @param age  the age of the staff member in whole years
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /**
     * Returns the job title of this staff member.
     *
     * @return the job title
     */
    public String getRole() {
        return role;
    }

    /**
     * Changes the job title of this staff member.
     *
     * @param role the new job title, must not be blank
     * @throws IllegalArgumentException if the role is null or blank
     */
    public void setRole(String role) {
        this.role = Validation.requireText(role, "Role");
    }

    /**
     * Returns how many inspections this staff member has carried out today.
     *
     * @return the number of completed inspections
     */
    public int getInspectionsCarriedOut() {
        return inspectionsCarriedOut;
    }

    /**
     * Inspects something that can be inspected and records the result.
     *
     * <p>This is the single method promised by the brief:
     * {@code staff.performInspection(somethingThatCanBeInspected)}. The same call
     * works for a {@link Ride} and for a {@link Toilet}, because both honour the
     * {@link Inspectable} contract, even though they share no common ancestor.</p>
     *
     * <p>The sequence is deliberately fixed here rather than in the inspected
     * object: close the item so it cannot be used, record the outcome, then
     * reopen it. Each inspected object only supplies its own way of storing the
     * report.</p>
     *
     * @param target the ride, toilet or other item to inspect
     * @param passed {@code true} if the item passed the inspection
     * @param notes  a short note describing what was checked or repaired
     */
    public void performInspection(Inspectable target, boolean passed, String notes) {
        if (target == null) {
            ConsoleLogger.warn("INSPECT | " + getName() + " was asked to inspect nothing; the request was ignored");
            return;
        }

        ConsoleLogger.log("INSPECT | " + getName() + " (" + role + ") starts inspecting "
                + target.getInspectionName());

        // Step 1: close the item so nobody can use it while the work is underway.
        target.closeForInspection();
        ConsoleLogger.log("INSPECT | status while the inspection is underway: " + target.getUsageStatus());

        // Step 2: record the result inside the item itself.
        target.recordInspection(getName(), passed, notes);
        inspectionsCarriedOut++;

        // Step 3: reopen the item so normal operation can continue.
        target.openForUse();
        ConsoleLogger.log("INSPECT | " + target.getInspectionName() + " inspected; status is now "
                + target.getUsageStatus() + " | " + target.getLastInspectionReport());
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "Staff"}
     */
    @Override
    public String getPersonType() {
        return "Staff";
    }

    /**
     * Returns every detail of this staff member, including the role-specific
     * information, in a readable form.
     *
     * @return a description of this staff member
     */
    @Override
    public String toString() {
        return "Staff[id=" + getId()
                + ", name=" + getName()
                + ", age=" + getAge()
                + ", role=" + role
                + ", inspections=" + inspectionsCarriedOut + "]";
    }
}
