package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.StringWriter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/** Additional tests for department JSON serialization. */
public class DepartmentJsonTest {

    @Test
    public void testToJsonString() throws Exception {
        Department department = new Department(3, "Warehouse", 106);
        String expected = "{\"id\":3,\"description\":\"Warehouse\",\"terminalid\":106}";

        assertEquals(Jsoner.deserialize(expected), Jsoner.deserialize(department.toJson()));
    }

    @Test
    public void testToJsonWriter() throws Exception {
        Department department = new Department(1, "Assembly", 103);
        StringWriter writer = new StringWriter();
        String expected = "{\"id\":1,\"description\":\"Assembly\",\"terminalid\":103}";

        department.toJson(writer);

        assertEquals(Jsoner.deserialize(expected), Jsoner.deserialize(writer.toString()));
    }

    @Test
    public void testSpecialCharactersAndOriginalToString() throws Exception {
        Department department = new Department(7, "Office \"West\" \\ Support", 110);
        JsonObject actual = (JsonObject) Jsoner.deserialize(department.toJson());

        assertEquals("Office \"West\" \\ Support", actual.get("description"));
        assertEquals("#7 (Office \"West\" \\ Support), Terminal ID: 110",
                department.toString());
    }
}
