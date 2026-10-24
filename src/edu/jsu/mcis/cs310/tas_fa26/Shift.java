package edu.jsu.mcis.cs310.tas_fa26;
import java.time.LocalTime;
import java.util.Map;
/**
 * <p>Represents a work shift and the rules used to adjust 
 * punches (grace period, dock penalty, lunch, and rounding).</p>
 * @author Mohammad Shazadul Hasan
 */
public class Shift {
    
    /**
     * <p>The description of the shift.</p>
     */
    private final String description;
    
    /**
     * <p>The shift ID.</p>
     * <p>The grace period in minutes.</p>
     * <p>The dock penalty in minutes.</p>
     * <p>The length of the shift in minutes.</p>
     * <p>The length of the lunch break in minutes.</p>
     * <p>The lunch threshold in minutes.</p>
     * <p>The rounding interval in minutes.</p>
     */
    private final int id, graceperiod, dockpenalty, shiftduration, lunchduration, lunchthreshold, roundinterval;
    
    /**
     * <p>The time the shift starts.</p>
     * <p>The time the shift ends.</p>
     * <p>The time lunch starts.</p>
     * <p>The time lunch ends.</p>
     */
    private final LocalTime shiftstart, shiftstop, lunchstart,lunchstop;
    
    /**
     * <p>Creates a shift from a map of database values. The shift and
     * lunch durations are calculated from the start and stop times.</p>
     * @param data the shift values, keyed by column name (as strings)
     */
    public Shift(Map<String, String> data) {  // constructor
        
       
        this.description = data.get("description");  // for strings
        
        this.id = Integer.parseInt(data.get("id"));  // for integers
        this.graceperiod = Integer.parseInt(data.get("graceperiod"));
        this.dockpenalty = Integer.parseInt(data.get("dockpenalty"));
        this.roundinterval = Integer.parseInt(data.get("roundinterval"));
        this.lunchthreshold = Integer.parseInt(data.get("lunchthreshold"));
        
        
        this.shiftstart = LocalTime.parse(data.get("shiftstart")); // for localTime
        this.shiftstop = LocalTime.parse(data.get("shiftstop"));
        this.lunchstart = LocalTime.parse(data.get("lunchstart"));
        this.lunchstop = LocalTime.parse(data.get("lunchstop"));
        
        // calculation for total time taken out of lunch & shift
        this.lunchduration = (lunchstop.getHour() * 60 + lunchstop.getMinute()) - (lunchstart.getHour() * 60 + lunchstart.getMinute());
        this.shiftduration = (shiftstop.getHour() * 60 + shiftstop.getMinute()) - (shiftstart.getHour() * 60 + shiftstart.getMinute()) + (shiftstop.isBefore(shiftstart) ? 24 * 60 : 0);
    }
    // getters for all fields
    
    /**
     * <p>Gets the shift description.</p>
     * @return the description
     */
    public String getdescription() {
        return description;
    }

     /**
     * <p>Gets the shift ID.</p>
     * @return the shift ID
     */
    public int getid() {
        return id;
    }

    /**
     * <p>Gets the grace period.</p>
     * @return the grace period in minutes
     */
    public int getgraceperiod() {
        return graceperiod;
    }

    /**
     * <p>Gets the dock penalty.</p>
     * @return the dock penalty in minutes
     */
    public int getdockpenalty() {
        return dockpenalty;
    }

    /**
     * <p>Gets the shift duration.</p>
     * @return the shift duration in minutes
     */
    public int getshiftduration() {
        return shiftduration;
    }

    /**
     * <p>Gets the lunch duration.</p>
     * @return the lunch duration in minutes
     */

    public int getlunchduration() {
        return lunchduration;
    }

    /**
     * <p>Gets the lunch threshold.</p>
     * @return the lunch threshold in minutes
     */
    public int getlunchthreshold() {
        return lunchthreshold;
    }

    /**
     * <p>Gets the rounding interval.</p>
     * @return the rounding interval in minutes
     */
    public int getroundinterval() {
        return roundinterval;
    }

    /**
     * <p>Gets the shift start time.</p>
     * @return the start time
     */
    public LocalTime getshiftstart() {
        return shiftstart;
    }

    /**
     * <p>Gets the shift end time.</p>
     * @return the end time
     */
    public LocalTime getshiftstop() {
        return shiftstop;
    }

    /**
     * <p>Gets the lunch start time.</p>
     * @return the lunch start time
     */
    public LocalTime getlunchstart() {
        return lunchstart;
    }

    /**
     * <p>Gets the lunch end time.</p>
     * @return the lunch end time
     */

    public LocalTime getlunchstop() {
        return lunchstop;
    }
    
    // toString to produce output
    /**
     * <p>Returns the shift description, times, and durations as a string.</p>
     * @return the formatted string
     */
    @Override
    public String toString() {
    return description + ": " + shiftstart + " - " + shiftstop + " (" + shiftduration + " minutes); Lunch: " + lunchstart + " - " + lunchstop + " (" + lunchduration + " minutes)";
    }
    
}
