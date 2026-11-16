package edu.jsu.mcis.cs310.tas_fa26;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;



/**
 *<p>Represents a single clock punch by an employee, 
 * including its original and adjusted timestamps.</p>
 * @author Mohammad Shazadul Hasan
 */
public class Punch implements Jsonable {
    
    /**
     * <p>The punch ID, or null if the punch has not been saved yet.</p>
     */
    private final Integer id;
    
    /**
     * <p>The ID of the terminal where the punch was made.</p>
     */
    private final int terminalid;
    
    /**
     * <p>The badge used to make the punch.</p>
     */
    private final Badge badge;
    
    /**
     * <p>The timestamp of the punch as it was recorded.</p>
     */
    private final LocalDateTime originaltimestamp;
    
    /**
     * <p>The type of punch event.</p>
     */
    private final EventType punchtype;
    
    /**
     * <p>The type of adjustment applied to the punch.</p>
     */
    private PunchAdjustmentType adjustmenttype; // not fixed as interchangable
    
    /**
     * <p>The timestamp after adjustment, or null if the punch has not been
     * adjusted.</p>
     */
    private LocalDateTime adjustedtimestamp;
    
    /**
     * <p>Creates a punch that already exists, 
     * with a known ID and timestamp.</p>
     * @param id the punch ID
     * @param terminalid the terminal ID
     * @param badge the badge used
     * @param originaltimestamp the recorded timestamp
     * @param punchtype the type of punch event
     */
    public Punch(int id, int terminalid, Badge badge, LocalDateTime originaltimestamp, EventType punchtype) {
    // setters
    this.id = id;
    this.terminalid = terminalid;
    this.badge = badge;
    this.originaltimestamp = originaltimestamp;
    this.punchtype = punchtype;
    this.adjustedtimestamp = null;
    this.adjustmenttype = PunchAdjustmentType.NONE;
    }
    // second constructor 
    /**
     * <p>Creates a new punch with no ID, timestamped with the current
     * date and time.</p>
     * @param terminalid the terminal ID
     * @param badge the badge used
     * @param punchtype the type of punch event
     */
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now().withNano(0);
        this.punchtype = punchtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = PunchAdjustmentType.NONE;
    }
    // getters
    
    /**
     * <p>Gets the punch ID.</p>
     * @return the punch ID
     */
    public int getId(){
    return id;
    }
    
    /**
     * <p>Gets the terminal ID.</p>
     * @return the terminal ID
     */
    public int getTerminalid(){
        return terminalid;
    }
    
    /**
     * <p>Gets the badge used for the punch.</p>
     * @return the badge
     */
    public Badge getBadge(){
        return badge;
    }
    
    /**
     * <p>Gets the original timestamp.</p>
     * @return the original timestamp
     */
    public LocalDateTime getOriginaltimestamp(){
        return originaltimestamp;
    }
    
    /**
     * <p>Gets the punch type.</p>
     * @return the punch type
     */
    public EventType getPunchtype(){
        return punchtype;
    }
    // adjustment getters
    /**
     * <p>Gets the adjusted timestamp.</p>
     * @return the adjusted timestamp, 
     * or null if the punch has not been adjusted
     */
    public LocalDateTime getAdjustedtimestamp(){
        return adjustedtimestamp;
    }

    /**
     * <p>Gets the adjustment type.</p>
     * @return the adjustment type
     */
    public PunchAdjustmentType getAdjustmenttype(){
        return adjustmenttype;
    }
    
    // printOriginal() portion to print statement for time
    /**
     * <p>Returns the original punch as a string, 
     * showing the badge ID,
     * punch type, day, date, and time.</p>
     * @return the formatted original punch
     */
    public String printOriginal(){
        String day = originaltimestamp.getDayOfWeek().toString().substring(0, 3);
        String month = String.format("%02d", originaltimestamp.getMonthValue());
        String date = String.format("%02d", originaltimestamp.getDayOfMonth());
        String hour = String.format("%02d", originaltimestamp.getHour());
        String minute = String.format("%02d", originaltimestamp.getMinute());
        String second = String.format("%02d", originaltimestamp.getSecond());

        return "#" + badge.getId() + " " + punchtype + ": "
                + day + " " + month + "/" + date + "/"
                + originaltimestamp.getYear() + " "
                + hour + ":" + minute + ":" + second;
    }
    
    // getters
    /**
     * <p>Returns the adjusted punch as a string, 
     * showing the badge ID,
     * punch type, day, date, time, and adjustment type.</p>
     * @return the formatted adjusted punch
     */
    public String printAdjusted(){
        String day = adjustedtimestamp.getDayOfWeek().toString().substring(0, 3);
        String date = String.format("%02d/%02d/%04d",
                adjustedtimestamp.getMonthValue(),
                adjustedtimestamp.getDayOfMonth(),
                adjustedtimestamp.getYear());
        String time = String.format("%02d:%02d:%02d",
                adjustedtimestamp.getHour(),
                adjustedtimestamp.getMinute(),
                adjustedtimestamp.getSecond());

        return "#" + badge.getId() + " " + punchtype + ": "
                + day + " " + date + " " + time
                + " (" + adjustmenttype + ")";
    }
    
    /**
     * <p>Adjusts this punch according to the rules of the given shift
     * (grace period, dock penalty, lunch break, and rounding interval),
     * Sets the adjusted timestamp and the adjustment type.</p>
     * @param s the shift whose rules are applied
     */
    public void adjust(Shift s){
        LocalDateTime t = originaltimestamp;
        // Use the schedule for the day of this punch, including overrides.
        DailySchedule daily = s.getDailySchedule(t.getDayOfWeek());
        int interval = daily.getroundinterval();
        // Some day-off records may not specify an interval.
        if (interval <= 0) {
            interval = s.getroundinterval();
        }

        int time = t.getHour() * 60 + t.getMinute();
        int start = daily.getshiftstart().getHour() * 60 + daily.getshiftstart().getMinute();
        int stop = daily.getshiftstop().getHour() * 60 + daily.getshiftstop().getMinute();
        int lunchStart = daily.getlunchstart().getHour() * 60 + daily.getlunchstart().getMinute();
        int lunchStop = daily.getlunchstop().getHour() * 60 + daily.getlunchstop().getMinute();
        
        if (punchtype == EventType.TIME_OUT) {
            adjustedtimestamp = t;
            adjustmenttype = PunchAdjustmentType.NONE;
            return;
        }

        // Weekends and days off use interval rounding, not shift start/stop rules.
        boolean dayOff = daily.getshiftstart().equals(daily.getshiftstop());
        if (t.getDayOfWeek().getValue() >= 6 || dayOff) {
            adjustedtimestamp = round(t, interval);
            if(t.getMinute() % interval == 0 && t.getSecond() == 0) {
                adjustmenttype = PunchAdjustmentType.NONE;
            }else{
                adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
            }
            return;
        }

        // clock in session
        if (punchtype == EventType.CLOCK_IN){
            // early clock in
            if (time >= start - interval && time <= start){
                adjustedtimestamp = t.withHour(start / 60).withMinute(start % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }
            // clock in during lunch

            if (time > lunchStart && time < lunchStop){ 
                adjustedtimestamp = t.withHour(lunchStop / 60).withMinute(lunchStop % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.LUNCH_STOP;
                return;
            }

            if (time >= start && time <= start + daily.getgraceperiod()){
                adjustedtimestamp = t.withHour(start / 60).withMinute(start % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }

            // dock penalty
            if (time > start + daily.getgraceperiod() && time <= start + daily.getgraceperiod() + daily.getdockpenalty()){
                adjustedtimestamp = t.withHour((start + daily.getdockpenalty()) / 60).withMinute((start + daily.getdockpenalty()) % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }
        }

        // clock out session
        if (punchtype == EventType.CLOCK_OUT){
            
            if (time > lunchStart && time < lunchStop){
                adjustedtimestamp = t.withHour(lunchStart / 60).withMinute(lunchStart % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.LUNCH_START;
                return;
            }
            if (time >= stop && time <= stop + interval){
                adjustedtimestamp = t.withHour(stop / 60).withMinute(stop % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }
            if (time < stop && time >= stop - daily.getgraceperiod()){
                adjustedtimestamp = t.withHour(stop / 60).withMinute(stop % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }
            if (time >= stop - daily.getgraceperiod() - daily.getdockpenalty()
                && time < stop - daily.getgraceperiod()){
                int dock = stop - daily.getdockpenalty();
                adjustedtimestamp = t.withHour(dock / 60).withMinute(dock % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }
        }

        if (t.getMinute() % interval == 0) {
            adjustedtimestamp = t.withSecond(0).withNano(0);
            adjustmenttype = PunchAdjustmentType.NONE;
        } else{
            adjustedtimestamp = round(t, interval);
            adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
        }
    }
    
    /**
     * <p>Rounds a timestamp to the nearest multiple of the given interval
     * and clears the seconds.</p>
     * @param t the timestamp to round
     * @param interval the rounding interval in minutes
     * @return the rounded timestamp
     */
    private LocalDateTime round(LocalDateTime t, int interval){
        // ataining minutes
        int minute = t.getMinute();
        int lower = minute / interval * interval;
        int upper = lower + interval;

        if ((minute - lower) * 60 + t.getSecond()
        < (upper - minute) * 60 - t.getSecond()){
            // round down
            minute = lower;
        } else{
            // round up
            minute = upper;
        }

        // increase an hour
        if (minute == 60){
            return t.plusHours(1).withMinute(0).withSecond(0).withNano(0);
        }

        return t.withMinute(minute).withSecond(0).withNano(0);
    }
    
    /**
     * <p>Returns the original punch as a string.</p>
     * @return the same value as {@link #printOriginal()}
     */
    @Override
    public String toString(){
        return printOriginal();
    }
    /**
 * Converts this punch into a JSON string, including
 * the badge, event type, timestamps, and adjustment details.
 *
 * @return the JSON representation of this punch
 */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /**
 * Writes the JSON representation of this punch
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
 * Creates a JSON object containing the punch information.
 *
 * @return the JSON object representing this punch
 */
    private JsonObject toJsonObject() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern(
                "EEE MM/dd/yyyy HH:mm:ss", Locale.ENGLISH);
        JsonObject json = new JsonObject();
        json.put("id", id);
        json.put("terminalid", terminalid);
        json.put("eventtype", punchtype == null ? null : punchtype.toString());
        json.put("badge", badge);
        json.put("originaltimestamp", originaltimestamp == null
                ? null : originaltimestamp.format(format));
        json.put("adjustedtimestamp", adjustedtimestamp == null
                ? null : adjustedtimestamp.format(format));
        json.put("adjustmenttype", adjustmenttype == null
                ? null : adjustmenttype.toString());
        return json;
    }
}
