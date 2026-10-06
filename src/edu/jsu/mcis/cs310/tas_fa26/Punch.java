package edu.jsu.mcis.cs310.tas_fa26;
import java.time.LocalDateTime;

/**
 *
 * @author Mohammad Shazadul Hasan
 */
public class Punch {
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
    public int getId() {
    return id;
    }
    public int getTerminalid() {
        return terminalid;
    }
    public Badge getBadge() {
        return badge;
    }
    public LocalDateTime getOriginaltimestamp() {
        return originaltimestamp;
    }
    public EventType getPunchtype() {
        return punchtype;
    }
    // adjustment getters
    public LocalDateTime getAdjustedtimestamp() {
        return adjustedtimestamp;
    }

    public PunchAdjustmentType getAdjustmenttype() {
        return adjustmenttype;
    }
    // printOriginal() portion to print statement for time
    public String printOriginal() {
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
    @Override
    public String toString() {
        return printOriginal();
    }
}
