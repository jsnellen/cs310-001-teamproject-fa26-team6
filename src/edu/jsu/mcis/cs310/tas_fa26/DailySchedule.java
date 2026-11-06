package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Stores the shift and lunch schedule for a single day.
 * @author kunal
 */
public class DailySchedule implements Jsonable {

    private final LocalTime shiftstart;
    private final LocalTime shiftstop;
    private final LocalTime lunchstart;
    private final LocalTime lunchstop;

    private final int roundinterval;
    private final int graceperiod;
    private final int dockpenalty;
    private final int lunchthreshold;

    private final int lunchduration;
    private final int shiftduration;

    /**
     * Creates a daily schedule using values from the database.
     * Shift and lunch durations are calculated from
     * the start and stop times.
     * @param data map containing the schedule values
     */
    public DailySchedule(Map<String, String> data) {

        roundinterval = Integer.parseInt(data.get("roundinterval"));
        graceperiod = Integer.parseInt(data.get("graceperiod"));
        dockpenalty = Integer.parseInt(data.get("dockpenalty"));
        lunchthreshold = Integer.parseInt(data.get("lunchthreshold"));

        shiftstart = LocalTime.parse(data.get("shiftstart"));
        shiftstop = LocalTime.parse(data.get("shiftstop"));
        lunchstart = LocalTime.parse(data.get("lunchstart"));
        lunchstop = LocalTime.parse(data.get("lunchstop"));

        lunchduration = (lunchstop.getHour() * 60 + lunchstop.getMinute())
                - (lunchstart.getHour() * 60 + lunchstart.getMinute())
                + (lunchstop.isBefore(lunchstart) ? 24 * 60 : 0);

        shiftduration = (shiftstop.getHour() * 60 + shiftstop.getMinute())
                - (shiftstart.getHour() * 60 + shiftstart.getMinute())
                + (shiftstop.isBefore(shiftstart) ? 24 * 60 : 0);
    }

    /** @return the shift start time */
    public LocalTime getshiftstart() { return shiftstart; }

    /** @return the shift end time */
    public LocalTime getshiftstop() { return shiftstop; }

    /** @return the lunch start time */
    public LocalTime getlunchstart() { return lunchstart; }

    /** @return the lunch end time */
    public LocalTime getlunchstop() { return lunchstop; }

    /** @return the rounding interval in minutes */
    public int getroundinterval() { return roundinterval; }

    /** @return the grace period in minutes */
    public int getgraceperiod() { return graceperiod; }

    /** @return the dock penalty in minutes */
    public int getdockpenalty() { return dockpenalty; }

    /** @return the lunch threshold in minutes */
    public int getlunchthreshold() { return lunchthreshold; }

    /** @return the lunch duration in minutes */
    public int getlunchduration() { return lunchduration; }

    /** @return the shift duration in minutes */
    public int getshiftduration() { return shiftduration; }

    /**
 * Converts this daily schedule into a JSON string.
 *
 * @return the JSON representation of this daily schedule
 */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /**
 * Writes the JSON representation of this daily schedule
 * to the specified Writer.
 *
 * @param writable the Writer receiving the JSON
 * @throws IOException if an error occurs while writing
 */
    @Override
    public void toJson(Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    /**
 * Creates a JSON object containing the daily schedule's
 * shift times, lunch times, and adjustment settings.
 *
 * @return the JSON object representing this daily schedule
 */
    private JsonObject toJsonObject() {
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss");
        JsonObject json = new JsonObject();
        json.put("shiftstart", shiftstart.format(timeFormat));
        json.put("shiftstop", shiftstop.format(timeFormat));
        json.put("lunchstart", lunchstart.format(timeFormat));
        json.put("lunchstop", lunchstop.format(timeFormat));
        json.put("roundinterval", roundinterval);
        json.put("graceperiod", graceperiod);
        json.put("dockpenalty", dockpenalty);
        json.put("lunchthreshold", lunchthreshold);
        return json;
    }
}
