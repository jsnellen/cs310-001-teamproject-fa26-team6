package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p>Represents an employee badge.</p>
 * @author Mohammad
 */

public class Badge {
    
    /**
     * <p>The unique ID of the badge and 
     * A description of the badge, 
     * such as the employee's name.</p>
     */
    private final String id, description;

    /**
     * <p>Creates a badge.</p>
     * @param id the badge ID
     * @param description the badge description
     */
    public Badge(String id, String description) {
        this.id = id;
        this.description = description;
    }

    /**
     * <p>Gets the badge ID.</p>
     * @return the badge ID
     */
    public String getId() {
        return id;
    }

    /**
     * <p>Gets the badge description.</p>
     * @return the badge description
     */
    public String getDescription() {
        return description;
    }

    /**
     * <p>Returns the badge ID and description as a string.</p>
     * @return the formatted string
     */
    @Override
    public String toString() {

        StringBuilder s = new StringBuilder();

        s.append('#').append(id).append(' ');
        s.append('(').append(description).append(')');

        return s.toString();

    }

}
