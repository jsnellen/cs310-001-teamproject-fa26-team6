
package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * <p>The types of punch events.</p>
 */
public enum EventType implements JsonKey {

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
     * <p>The description of this event type.</p>
     */
    private final String description;

    /**
     * <p>All available event types.</p>
     */
    private static final EventType[] VALUES = values();

    /**
     * <p>Creates an event type.</p>
     *
     * @param d the description
     */
    private EventType(String d) {
        description = d;
    }

    /**
     * <p>Returns the description of this event type.</p>
     *
     * @return the description
     */
    @Override
    public String toString() {
        return description;
    }

    /**
     * <p>Returns the lowercase JSON key for this event type.</p>
     *
     * @return the JSON key
     */
    @Override
    public String getKey() {
        return this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * <p>Returns the JSON value for this event type.</p>
     *
     * @return the event type description
     */
    @Override
    public Object getValue() {
        return this.description;
    }

    /**
     * <p>Serializes all event types into a JSON array.</p>
     *
     * @return the JSON representation of all event types
     */
    public static String toJson() {
        JsonArray json = new JsonArray();

        for (int i = 0; i < VALUES.length; ++i) {
            JsonObject value = new JsonObject();

            value.put("ordinal", VALUES[i].ordinal());
            value.put("name", VALUES[i].name());
            value.put("description", VALUES[i].description);

            json.add(value);
        }

        return Jsoner.serialize(json);
    }
}
