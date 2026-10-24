package edu.jsu.mcis.cs310.tas_fa26;

/**
 * <p> The types of punch events.</p>
 */
public enum EventType {

    /**
    * <p>A clock-out punch.</p>
    */
    CLOCK_OUT("CLOCK OUT"),
    
    /**
    * <p>A clock-in punch.</p>
    */
    CLOCK_IN("CLOCK IN"),
    
    /**
    * <p>A time-out punch.</p>
    */
    TIME_OUT("TIME OUT");

    /**
    * <p> The description of this event type.</p>
    */
    private final String description;

    /**
    * <p> Creates an event type.</p>
    * @param d the description
    */
    private EventType(String d) {
        description = d;
    }

    /**
     * <p> Returns the description of this event type.</p>
     * @return the description
     */
    @Override
    public String toString() {
        return description;
    }

}
