
package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonKey;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * <p>The types of adjustment that can be applied to a punch.</p>
 */
public enum PunchAdjustmentType implements JsonKey {

    /**
     * <p>The punch was not adjusted.</p>
     */
    NONE("None"),

    /**
     * <p>The punch was adjusted to the start of the shift.</p>
     */
    SHIFT_START("Shift Start"),

    /**
     * <p>The punch was adjusted to the end of the shift.</p>
     */
    SHIFT_STOP("Shift Stop"),

    /**
     * <p>The punch was adjusted by the dock penalty.</p>
     */
    SHIFT_DOCK("Shift Dock"),

    /**
     * <p>The punch was adjusted to the start of lunch.</p>
     */
    LUNCH_START("Lunch Start"),

    /**
     * <p>The punch was adjusted to the end of lunch.</p>
     */
    LUNCH_STOP("Lunch Stop"),

    /**
     * <p>The punch was rounded to the nearest interval.</p>
     */
    INTERVAL_ROUND("Interval Round");

    /**
     * <p>The description of this adjustment type.</p>
     */
    private final String description;

    /**
     * <p>All available punch adjustment types.</p>
     */
    private static final PunchAdjustmentType[] VALUES = values();

    /**
     * <p>Creates an adjustment type.</p>
     *
     * @param d the description
     */
    private PunchAdjustmentType(String d) {
        description = d;
    }

    /**
     * <p>Returns the description of the adjustment type.</p>
     *
     * @return the description
     */
    @Override
    public String toString() {
        return description;
    }

    /**
     * <p>Returns the lowercase JSON key for this adjustment type.</p>
     *
     * @return the JSON key
     */
    @Override
    public String getKey() {
        return this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * <p>Returns the JSON value for this adjustment type.</p>
     *
     * @return the adjustment type description
     */
    @Override
    public Object getValue() {
        return this.description;
    }

    /**
     * <p>Serializes all adjustment types into a JSON array.</p>
     *
     * @return the JSON representation of all adjustment types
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
