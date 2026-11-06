package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;

/**
 *<p>Represents a department and the terminal assigned to it.</p>
 * @author kunal
 */
public class Department implements Jsonable {

    // variables
    /**
     * <p>The unique ID of the department
     * and the ID of the terminal assigned to the
     * department.</p>
     */
    private final int id, terminalid;

    /**
     * <p>The name of the department.</p>
     */
    private final String description;

    // constructor
    /**
     * <p>Creates a department.</p>
     * @param id the department ID
     * @param description the department name
     * @param terminalid the ID of the department's terminal
     */
    public Department (int id, String description, int terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
    }

    // getters
    /**
     * <p>Gets the department ID.</p>
     * @return the department ID
     */
    public int getId() {
        return id;
    }

    /**
     * <p>Gets the department name.</p>
     * @return the department name
     */
    public String getDescription() {
        return description;
    }

    /**
     * <p>Gets the terminal ID.</p>
     * @return the terminal ID
     */
    public int getTerminalId() {
        return terminalid;
    }

    /**
     * <p>Returns the department ID, name and terminal ID
     * as a string.</p>
     * @return the formatted string
     */
    @Override
    public String toString() {
        // expected: "#1 (Assembly), Terminal ID: 103"
        StringBuilder k = new StringBuilder();
        k.append('#').append(id).append(" (").append(description).append(')');
        k.append(", Terminal ID: ").append(terminalid);
        return k.toString();
    }

    /** Returns this department as a JSON string. */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /** Writes this department as JSON for nested serialization. */
    @Override
    public void toJson(Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    /** Builds the JSON data shared by both serialization methods. */
    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        json.put("id", id);
        json.put("description", description);
        json.put("terminalid", terminalid);
        return json;
    }
}
