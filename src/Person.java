/**
 * The features that every person in the park shares: an identifier, a name and
 * an age.
 *
 * <p>This is an <b>abstract</b> class. Nothing in the park is "just a person" -
 * a person is always either a member of {@link Staff} or a {@link Visitor} - so
 * the class cannot be instantiated directly. It exists so that the common state
 * and behaviour is written once and inherited by both subclasses
 * (abstraction + inheritance).</p>
 *
 * <p><b>Encapsulation:</b> all fields are private. They can be read through
 * getters, but the only way to change the name or the age is through a setter,
 * and every setter validates its input, so an object can never be pushed into an
 * invalid state. The id is {@code final}: a person's identity never changes, so
 * there is deliberately no setter for it.</p>
 *
 * @author Boao Du
 * @version 1.0
 */
public abstract class Person {

    /** The identifier of the person. Digits only, and fixed for the object's life. */
    private final String id;

    /** The full name of the person. */
    private String name;

    /** The age of the person, in whole years. */
    private int age;

    /**
     * Creates a person. Only subclasses can call this, because the class is
     * abstract.
     *
     * @param id   the identifier of the person, digits only
     * @param name the full name of the person
     * @param age  the age of the person in whole years
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Person(String id, String name, int age) {
        this.id = Validation.requireDigits(id, "Person id");
        setName(name);          // reuse the setters so the rules live in one place
        setAge(age);
    }

    /**
     * Returns the identifier of this person.
     *
     * @return the identifier, digits only
     */
    public final String getId() {
        return id;
    }

    /**
     * Returns the name of this person.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the name of this person.
     *
     * @param name the new name, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        this.name = Validation.requireText(name, "Name");
    }

    /**
     * Returns the age of this person.
     *
     * @return the age in whole years
     */
    public int getAge() {
        return age;
    }

    /**
     * Changes the age of this person.
     *
     * @param age the new age in whole years, 0 to 120
     * @throws IllegalArgumentException if the age is outside that range
     */
    public void setAge(int age) {
        this.age = Validation.requireRange(age, 0, 120, "Age");
    }

    /**
     * Describes what kind of person this is.
     *
     * <p>There is no sensible value at this level, so each subclass must supply
     * one. This is the abstract behaviour that makes {@link #toString()} work
     * for every kind of person without knowing which kind it is
     * (polymorphism).</p>
     *
     * @return a short label such as {@code "Staff"} or {@code "Visitor"}
     */
    public abstract String getPersonType();

    /**
     * Returns every detail of this person in a readable form.
     *
     * <p>Overriding {@code toString()} means that
     * {@code System.out.println(person)} automatically prints all of the
     * details, and so does every message that concatenates the object.</p>
     *
     * @return a description of this person
     */
    @Override
    public String toString() {
        return getPersonType() + "[id=" + id + ", name=" + name + ", age=" + age + "]";
    }
}
