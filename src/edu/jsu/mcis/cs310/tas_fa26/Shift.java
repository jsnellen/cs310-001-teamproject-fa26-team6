
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalTime;
import java.util.Map;

/**
 * Represents a work shift and its default daily schedule.
 * The existing getters are kept so older project code still works.
 *
 * @author Mohammad Shazadul Hasan
 */
public class Shift {

    private final int id;
    private final String description;
    private final DailySchedule defaultschedule;

    /** Creates a shift from its ID, description, and daily schedule values. */
    public Shift(Map<String, String> data) {
        this.id = Integer.parseInt(data.get("id"));
        this.description = data.get("description");

        // In Version 2, the shift times and rules belong to DailySchedule.
        this.defaultschedule = new DailySchedule(data);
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

    @Override
    public String toString() {
        return description + ": " + getshiftstart() + " - " + getshiftstop()
                + " (" + getshiftduration() + " minutes); Lunch: "
                + getlunchstart() + " - " + getlunchstop()
                + " (" + getlunchduration() + " minutes)";
    }
}
