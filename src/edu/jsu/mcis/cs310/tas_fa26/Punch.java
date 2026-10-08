package edu.jsu.mcis.cs310.tas_fa26;
import java.time.LocalDateTime;

/**
 *
 * @author Mohammad Shazadul Hasan
 */
public class Punch{
    private final Integer id;
    private final int terminalid;
    private final Badge badge;
    private final LocalDateTime originaltimestamp;
    private final EventType punchtype;
    private PunchAdjustmentType adjustmenttype; // not fixed as interchangable
    private LocalDateTime adjustedtimestamp;
    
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
    public Punch(int terminalid, Badge badge, EventType punchtype) {
        this.id = null;
        this.terminalid = terminalid;
        this.badge = badge;
        this.originaltimestamp = LocalDateTime.now();
        this.punchtype = punchtype;
        this.adjustedtimestamp = null;
        this.adjustmenttype = PunchAdjustmentType.NONE;
    }
    // getters
    public int getId(){
    return id;
    }
    public int getTerminalid(){
        return terminalid;
    }
    public Badge getBadge(){
        return badge;
    }
    public LocalDateTime getOriginaltimestamp(){
        return originaltimestamp;
    }
    public EventType getPunchtype(){
        return punchtype;
    }
    // adjustment getters
    public LocalDateTime getAdjustedtimestamp(){
        return adjustedtimestamp;
    }

    public PunchAdjustmentType getAdjustmenttype(){
        return adjustmenttype;
    }
    // printOriginal() portion to print statement for time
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
    
    public void adjust(Shift s){
        LocalDateTime t = originaltimestamp;

        int time = t.getHour() * 60 + t.getMinute();
        int start = s.getshiftstart().getHour() * 60 + s.getshiftstart().getMinute();
        int stop = s.getshiftstop().getHour() * 60 + s.getshiftstop().getMinute();
        int lunchStart = s.getlunchstart().getHour() * 60 + s.getlunchstart().getMinute();
        int lunchStop = s.getlunchstop().getHour() * 60 + s.getlunchstop().getMinute();
        
        if (punchtype == EventType.TIME_OUT) {
            adjustedtimestamp = t;
            adjustmenttype = PunchAdjustmentType.NONE;
            return;
        }

        // incase of weekends
        if (t.getDayOfWeek().getValue() >= 6) {
            adjustedtimestamp = round(t, s.getroundinterval());
            if(t.getMinute() % s.getroundinterval() == 0 && t.getSecond() == 0) {
                adjustmenttype = PunchAdjustmentType.NONE;
            }else{
                adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
            }
            return;
        }

        // clock in session
        if (punchtype == EventType.CLOCK_IN){
            // early clock in
            if (time >= start - s.getroundinterval() && time <= start){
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

            if (time >= start && time <= start + s.getgraceperiod()){
                adjustedtimestamp = t.withHour(start / 60).withMinute(start % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_START;
                return;
            }

            // dock penalty
            if (time > start + s.getgraceperiod() && time <= start + s.getgraceperiod() + s.getdockpenalty()){
                adjustedtimestamp = t.withHour((start + s.getdockpenalty()) / 60).withMinute((start + s.getdockpenalty()) % 60).withSecond(0).withNano(0);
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
            if (time >= stop && time <= stop + s.getroundinterval()){
                adjustedtimestamp = t.withHour(stop / 60).withMinute(stop % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }
            if (time < stop && time >= stop - s.getgraceperiod()){
                adjustedtimestamp = t.withHour(stop / 60).withMinute(stop % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_STOP;
                return;
            }
            if (time >= stop - s.getgraceperiod() - s.getdockpenalty()
                && time < stop - s.getgraceperiod()){
                int dock = stop - s.getdockpenalty();
                adjustedtimestamp = t.withHour(dock / 60).withMinute(dock % 60).withSecond(0).withNano(0);
                adjustmenttype = PunchAdjustmentType.SHIFT_DOCK;
                return;
            }
        }

        if (t.getMinute() % s.getroundinterval() == 0) {
            adjustedtimestamp = t.withSecond(0).withNano(0);
            adjustmenttype = PunchAdjustmentType.NONE;
        } else{
            adjustedtimestamp = round(t, s.getroundinterval());
            adjustmenttype = PunchAdjustmentType.INTERVAL_ROUND;
        }
    }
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
    @Override
    public String toString(){
        return printOriginal();
    }
}
