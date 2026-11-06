package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.StringWriter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/** Tests the two JSON serialization methods on a single badge. */
public class BadgeJsonTest {

    @Test
    public void testToJsonString() throws Exception {
        Badge badge = new Badge("DF19620C", "Forte, Genoveva G");

        String expected = "{\"id\":\"DF19620C\",\"description\":\"Forte, Genoveva G\"}";

        assertEquals(Jsoner.deserialize(expected), Jsoner.deserialize(badge.toJson()));
    }

    @Test
    public void testToJsonWriter() throws Exception {
        Badge badge = new Badge("DF19620C", "Forte, Genoveva G");
        StringWriter writer = new StringWriter();

        badge.toJson(writer);

        assertEquals(Jsoner.deserialize(badge.toJson()), Jsoner.deserialize(writer.toString()));
    }

    @Test
    public void testToJsonEscapesSpecialCharacters() throws Exception {
        Badge badge = new Badge("ABC12345", "Employee \"A\" \\ B");
        StringWriter writer = new StringWriter();

        badge.toJson(writer);

        assertEquals(Jsoner.deserialize(badge.toJson()), Jsoner.deserialize(writer.toString()));
    }
}
