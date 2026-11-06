package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.StringWriter;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/** Additional tests for daily schedule JSON serialization. */
public class DailyScheduleJsonTest {

    private Map<String, String> makeScheduleData() {
        Map<String, String> data = new HashMap<>();
        data.put("shiftstart", "07:00:00");
        data.put("shiftstop", "15:30:00");
        data.put("lunchstart", "12:00:00");
        data.put("lunchstop", "12:30:00");
        data.put("roundinterval", "15");
        data.put("graceperiod", "5");
        data.put("dockpenalty", "15");
        data.put("lunchthreshold", "360");
        return data;
    }

    @Test
    public void testToJsonString() throws Exception {
        DailySchedule schedule = new DailySchedule(makeScheduleData());
        String expected = "{\"shiftstart\":\"07:00:00\",\"shiftstop\":\"15:30:00\","
                + "\"lunchstart\":\"12:00:00\",\"lunchstop\":\"12:30:00\","
                + "\"roundinterval\":15,\"graceperiod\":5,\"dockpenalty\":15,"
                + "\"lunchthreshold\":360}";

        assertEquals(Jsoner.deserialize(expected), Jsoner.deserialize(schedule.toJson()));
    }

    @Test
    public void testToJsonWriter() throws Exception {
        DailySchedule schedule = new DailySchedule(makeScheduleData());
        StringWriter writer = new StringWriter();

        schedule.toJson(writer);

        assertEquals(Jsoner.deserialize(schedule.toJson()),
                Jsoner.deserialize(writer.toString()));
    }

    @Test
    public void testDayOffHasZeroShiftDuration() throws Exception {
        Map<String, String> data = makeScheduleData();
        data.put("shiftstart", "00:00:00");
        data.put("shiftstop", "00:00:00");
        DailySchedule dayOff = new DailySchedule(data);

        assertEquals(0, dayOff.getshiftduration());
        assertEquals(LocalTime.MIDNIGHT, dayOff.getshiftstart());
        assertEquals("00:00:00", Jsoner.deserialize(dayOff.toJson(),
                new com.github.cliftonlabs.json_simple.JsonObject()).get("shiftstart"));
    }
}
