package edu.jsu.mcis.cs310.tas_fa26;
import java.time.LocalTime;
import java.util.Map;
/**
 *
 * @author Mohammad Shazadul Hasan
 */
public class Shift {
    private final String description;
    private final int id, graceperiod, dockpenalty, shiftduration, lunchduration, lunchthreshold, roundinterval;
    private final LocalTime shiftstart, shiftstop, lunchstart,lunchstop;
    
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
    
        public String getdescription() {
        return description;
    }

    public int getid() {
        return id;
    }

    public int getgraceperiod() {
        return graceperiod;
    }

    public int getdockpenalty() {
        return dockpenalty;
    }

    public int getshiftduration() {
        return shiftduration;
    }

    public int getlunchduration() {
        return lunchduration;
    }

    public int getlunchthreshold() {
        return lunchthreshold;
    }

    public int getroundinterval() {
        return roundinterval;
    }

    public LocalTime getshiftstart() {
        return shiftstart;
    }

    public LocalTime getshiftstop() {
        return shiftstop;
    }

    public LocalTime getlunchstart() {
        return lunchstart;
    }

    public LocalTime getlunchstop() {
        return lunchstop;
    }
    // toString to produce output
    @Override
    public String toString() {
    return description + ": " + shiftstart + " - " + shiftstop + " (" + shiftduration + " minutes); Lunch: " + lunchstart + " - " + lunchstop + " (" + lunchduration + " minutes)";
    }
    
}
