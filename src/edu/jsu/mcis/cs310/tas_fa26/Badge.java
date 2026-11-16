package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.util.zip.CRC32;

/**
 * <p>Represents an employee badge.</p>
 * @author Mohammad
 */
public class Badge implements Jsonable {

    /**
     * <p>The unique ID of the badge and
     * a description of the badge,
=======
public class Badge implements Jsonable {
    

    /**
     * <p>The unique ID of the badge and
     * A description of the badge, 
>>>>>>> Stashed changes
     * such as the employee's name.</p>
     */
    private final String id;

    private String description;

    /**
     * <p>Creates a badge.</p>
     * @param id the badge ID
     * @param description the badge description
     */
    public Badge(String id, String description) {
        this.id = id;
        this.description = description;
    }
    public Badge(String description) {
        CRC32 crc = new CRC32();
        crc.update(description.getBytes());

        this.id = String.format("%08X", crc.getValue());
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
    
    public void setDescription (String description) {
        this.description = description;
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
    
    @Override
    public String toJson() {
        final JsonObject json = toJsonObject ();
        return Jsoner.serialize(json);
    }
    
    @Override
    public void toJson (final Writer writable) throws IOException {
        final JsonObject json = toJsonObject ();
        json.toJson(writable);
    }
    
    private JsonObject toJsonObject () {
        JsonObject json = new JsonObject ();
        json.put("id", this.id);
        json.put("description", this.description);
        return json;
    }

}
