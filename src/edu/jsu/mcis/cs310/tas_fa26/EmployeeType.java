package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import com.github.cliftonlabs.json_simple.JsonKey;


/**
 * <p> The types of employee: part-time or full time.</p>
 */
public enum EmployeeType implements JsonKey {

    /**
     * <p>A temporary or part-time employee.</p>
     */
    PART_TIME("Temporary / Part-Time"),
    /**
     * <p>A full-time employee.</p>
     */
    FULL_TIME("Full-Time");
    /**
     * <p>The description of this employee type.</p>
     */
    private final String description;

    /**
     * <p>Creates an employee type.</p>
     * @param d the description
     */
    private static final EmployeeType[] VALUES = values();
    
    private EmployeeType(String d) {
        description = d;
    }

    /**
     * <p>Returns the description this employee type.</p>
     * @return the description
     */
    @Override
    public String toString() {
        return description;
    }
    
    @Override
    public String getKey() {
        return this.name().toLowerCase();
    }
    
    @Override
    public Object getValue() {
        return this.description;
    }
    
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
