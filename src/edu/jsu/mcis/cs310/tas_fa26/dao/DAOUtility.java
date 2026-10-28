package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import edu.jsu.mcis.cs310.tas_fa26.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.TreeMap;
import java.util.HashMap;
import com.github.cliftonlabs.json_simple.Jsoner;

/**
 * <p>Utility methods for calculating punch totals and encoding punches
 * as JSON.</p>
 * @author Dhanraj Sah, Mohammad Shazadul Hasan, Kunal Khadka, Gaurav Duwedi, Jamal Stone
 */

public final class DAOUtility {
    
    /**
     * <p>Prevents this utility class from being instantiated.</p>
     */
     private DAOUtility() {
    }


     /**
     * <p>Calculates the total minutes worked in a list of adjusted punches,
     * subtracting the lunch duration if no lunch was clocked out and the
     * shift rules require it.</p>
     * @param dailypunchlist the adjusted punches for one day
     * @param shift the shift whose rules are applied
     * @return the total minutes worked
     */
    public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist,Shift shift) {

        if (dailypunchlist == null || dailypunchlist.isEmpty()
                || shift == null) {
            return 0;
        }

        int totalMinutes = 0;
        boolean lunchTaken = false;
        Punch clockInPunch = null;

        for (Punch punch : dailypunchlist) {

            EventType punchType = punch.getPunchtype();

            if (punchType == EventType.CLOCK_IN){

                clockInPunch = punch;

            }
            else if (punchType == EventType.CLOCK_OUT) {

                if (clockInPunch != null) {

                    LocalDateTime clockIn =
                            clockInPunch.getAdjustedtimestamp();

                    LocalDateTime clockOut =
                            punch.getAdjustedtimestamp();

                    if (clockIn != null && clockOut != null) {

                        long minutes =
                                ChronoUnit.MINUTES.between(clockIn, clockOut);

                        if (minutes > 0) {
                            totalMinutes += (int) minutes;
                        }
                    }

                    clockInPunch = null;
                }
            }
            else if (punchType == EventType.TIME_OUT) {

                clockInPunch = null;
            }
        }


        for (int i = 0; i < dailypunchlist.size() - 1; i++) {

            Punch first = dailypunchlist.get(i);
            Punch second = dailypunchlist.get(i + 1);

            if (first.getPunchtype() == EventType.CLOCK_OUT&& second.getPunchtype() == EventType.CLOCK_IN&& first.getAdjustedtimestamp() != null&& second.getAdjustedtimestamp() != null&& first.getAdjustedtimestamp().toLocalTime().equals(shift.getlunchstart())&& second.getAdjustedtimestamp().toLocalTime().equals(shift.getlunchstop())) {
                lunchTaken = true;
                break;
            }
        }

        if (!lunchTaken
            && totalMinutes > shift.getlunchthreshold()
            && totalMinutes >= shift.getshiftduration()) {
        totalMinutes -= shift.getlunchduration();
        }
        return Math.max(totalMinutes, 0);
    }
        
    
        /**
        * <p>Calculates the absenteeism percentage for a pay period, based on
        * the minutes worked compared to the minutes scheduled.</p>
        * @param punchlist the adjusted punches for the pay period
        * @param shift the shift whose rules are applied
        * @return the absenteeism percentage, rounded to two decimal places
        * @throws IllegalArgumentException if the shift is null or the scheduled
        * minutes are not positive
        */
        public static BigDecimal calculateAbsenteeism(ArrayList<Punch> punchlist, Shift shift) {

        if (shift == null) {
            throw new IllegalArgumentException("Shift cannot be null");
        }

        int scheduledMinutes = 5
                * (shift.getshiftduration() - shift.getlunchduration());

        if (scheduledMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Scheduled minutes must be positive");
        }

        Map<LocalDate, ArrayList<Punch>> dailyPunches = new TreeMap<>();

        if (punchlist != null) {
            for (Punch punch : punchlist) {
                LocalDateTime timestamp = punch.getAdjustedtimestamp();

                if (timestamp != null) {
                    LocalDate date = timestamp.toLocalDate();

                    dailyPunches.computeIfAbsent(
                            date, key -> new ArrayList<>()).add(punch);
                }
            }
        }

        int accruedMinutes = 0;

        for (Map.Entry<LocalDate, ArrayList<Punch>> entry: dailyPunches.entrySet()) {

        int dailyMinutes = calculateTotalMinutes(entry.getValue(), shift);
    accruedMinutes += dailyMinutes;
    }
        BigDecimal missedMinutes = BigDecimal.valueOf(
                scheduledMinutes - accruedMinutes);

        return missedMinutes.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(scheduledMinutes),2,RoundingMode.HALF_UP);
    }
        
        /**
        * <p>Encodes a list of adjusted punches as a JSON string.</p>
        * @param punchlist the adjusted punches to encode
        * @return the JSON string
        */
        public static String getPunchListAsJSON(ArrayList<Punch> punchlist) {

        ArrayList<HashMap<String, String>> jsonPunches = new ArrayList<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("EEE MM/dd/yyyy HH:mm:ss",
                        java.util.Locale.ENGLISH);

        for (Punch punch : punchlist) {

            HashMap<String, String> jsonPunch = new HashMap<>();

            jsonPunch.put("originaltimestamp",
                    punch.getOriginaltimestamp().format(formatter).toUpperCase(
                            java.util.Locale.ENGLISH));

            jsonPunch.put("badgeid", punch.getBadge().getId());

            jsonPunch.put("adjustedtimestamp",
                    punch.getAdjustedtimestamp().format(formatter).toUpperCase(
                            java.util.Locale.ENGLISH));

            jsonPunch.put("adjustmenttype",
                    punch.getAdjustmenttype().toString());

            jsonPunch.put("terminalid",
                    String.valueOf(punch.getTerminalid()));

            jsonPunch.put("id", String.valueOf(punch.getId()));

            jsonPunch.put("punchtype", punch.getPunchtype().toString());

            jsonPunches.add(jsonPunch);
        }

        return Jsoner.serialize(jsonPunches);
    }

     /**
     * <p>Encodes a list of adjusted punches for a pay period as a JSON
     * string, along with the total minutes and absenteeism percentage.</p>
     * @param punchlist the adjusted punches for the pay period
     * @param shift the shift whose rules are applied
     * @return the JSON string
     */
    public static String getPunchListPlusTotalsAsJSON(
            ArrayList<Punch> punchlist, Shift shift) {

        JsonObject json = new JsonObject();

        int totalMinutes = 0;
        Map<LocalDate, ArrayList<Punch>> dailyPunches = new TreeMap<>();

        for (Punch punch : punchlist) {
            LocalDate date = punch.getAdjustedtimestamp().toLocalDate();

            dailyPunches.computeIfAbsent(
                    date, key -> new ArrayList<>()).add(punch);
        }

        for (ArrayList<Punch> dailyList : dailyPunches.values()) {
            totalMinutes += calculateTotalMinutes(dailyList, shift);
        }

        BigDecimal absenteeism =
                calculateAbsenteeism(punchlist, shift);

        json.put("absenteeism", absenteeism.toPlainString() + "%");
        json.put("totalminutes", totalMinutes);

        try {
            json.put("punchlist",
                    Jsoner.deserialize(getPunchListAsJSON(punchlist)));
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        return Jsoner.serialize(json);

}
}