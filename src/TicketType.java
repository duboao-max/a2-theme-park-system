/**
 * The kinds of ticket a visitor can hold.
 *
 * <p>Using an {@code enum} instead of a {@code String} means the compiler stops
 * a visitor from being created with an invented ticket type, and it gives the
 * constant a natural ordering that can be used as a tie-breaker when sorting.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public enum TicketType {

    /** A child ticket. */
    CHILD("Child", 25.00),

    /** A standard adult ticket. */
    ADULT("Adult", 55.00),

    /** A concession ticket for students and seniors. */
    CONCESSION("Concession", 40.00);

    /** A printable label for the ticket type. */
    private final String label;

    /** The price of this kind of ticket, in Australian dollars. */
    private final double price;

    /**
     * Creates a ticket type constant.
     *
     * @param label the printable label
     * @param price the price in Australian dollars
     */
    TicketType(String label, double price) {
        this.label = label;
        this.price = price;
    }

    /**
     * Returns the printable label of this ticket type.
     *
     * @return the label, for example {@code "Concession"}
     */
    public String getLabel() {
        return label;
    }

    /**
     * Returns the price of this ticket type.
     *
     * @return the price in Australian dollars
     */
    public double getPrice() {
        return price;
    }
}
