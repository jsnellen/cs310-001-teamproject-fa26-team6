package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.DayOfWeek;

import java.time.LocalTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;


/**
 * Represents a work shift and its default daily schedule.
 * The existing getters are kept so older project code still works.
 *
 * @author Mohammad Shazadul Hasan
 */
public class Shift implements Jsonable {

    private final int id;
    private final String description;
    private final DailySchedule defaultschedule;
    private final Map<String, DailySchedule> schedule;

    /** Creates a shift from its ID, description, and daily schedule values. */
    public Shift(Map<String, String> data) {
        this.id = Integer.parseInt(data.get("id"));
        this.description = data.get("description");

        // In Version 2, the shift times and rules belong to DailySchedule.
        this.defaultschedule = new DailySchedule(data);

        // Create a separate default schedule for each business day.
        this.schedule = new LinkedHashMap<>();
        for (int day = 1; day <= 5; day++) {
            schedule.put(Integer.toString(day), new DailySchedule(data));
        }
    }

    public int getid() {
        return id;
    }

    public String getdescription() {
        return description;
    }

    /** Returns the default schedule associated with this shift. */
    public DailySchedule getDefaultschedule() {
        return defaultschedule;
    }

    /** Returns the schedule for a day, or the default when no entry exists. */
    public DailySchedule getDailySchedule(DayOfWeek day) {
        Objects.requireNonNull(day, "day");
        return schedule.getOrDefault(Integer.toString(day.getValue()), defaultschedule);
    }

    /** Returns the Monday-Friday schedule map without allowing external edits. */
    public Map<String, DailySchedule> getSchedule() {
        return Collections.unmodifiableMap(schedule);
    }

    /** Replaces one day's schedule with an override. */
    public void setDailySchedule(DayOfWeek day, DailySchedule dailySchedule) {
        Objects.requireNonNull(day, "day");
        schedule.put(Integer.toString(day.getValue()),
                Objects.requireNonNull(dailySchedule, "dailySchedule"));
    }

    // Keep these original methods for compatibility with earlier features.
    public LocalTime getshiftstart() {
        return defaultschedule.getshiftstart();
    }

    public LocalTime getshiftstop() {
        return defaultschedule.getshiftstop();
    }

    public LocalTime getlunchstart() {
        return defaultschedule.getlunchstart();
    }

    public LocalTime getlunchstop() {
        return defaultschedule.getlunchstop();
    }

    public int getroundinterval() {
        return defaultschedule.getroundinterval();
    }

    public int getgraceperiod() {
        return defaultschedule.getgraceperiod();
    }

    public int getdockpenalty() {
        return defaultschedule.getdockpenalty();
    }

    public int getlunchthreshold() {
        return defaultschedule.getlunchthreshold();
    }

    public int getlunchduration() {
        return defaultschedule.getlunchduration();
    }

    public int getshiftduration() {
        return defaultschedule.getshiftduration();
    }

    /** Returns this shift and its daily schedules as JSON. */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /** Writes the shift as JSON, including nested DailySchedule objects. */
    @Override
    public void toJson(Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        json.put("id", id);
        json.put("description", description);
        json.put("defaultschedule", defaultschedule);
        json.put("schedule", schedule);
        return json;
    }

    @Override
    public String toString() {
        return description + ": " + getshiftstart() + " - " + getshiftstop()
                + " (" + getshiftduration() + " minutes); Lunch: "
                + getlunchstart() + " - " + getlunchstop()
                + " (" + getlunchduration() + " minutes)";
    }
}
