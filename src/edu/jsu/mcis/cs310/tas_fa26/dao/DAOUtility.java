package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import edu.jsu.mcis.cs310.tas_fa26.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.TreeMap;

/**
 * <p>Utility methods for calculating punch totals and encoding punches
 * as JSON.</p>
 * @author Dhanraj Sah, Mohammad Shazadul Hasan, Kunal Khadka, Gaurav Duwedi, Jamal Stone
 */
public final class DAOUtility {

    /** Prevents this utility class from being instantiated. */
    private DAOUtility() {
    }

    /**
     * <p>Calculates the total minutes worked in a list of adjusted punches,
     * subtracting the lunch duration if no lunch was clocked out and the
     * daily schedule requires it.</p>
     * @param dailypunchlist the adjusted punches for one day
     * @param shift the shift whose rules are applied
     * @return the total minutes worked
     */
    public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist, Shift shift) {

        if (dailypunchlist == null || dailypunchlist.isEmpty()
                || shift == null) {
            return 0;
        }

        // Select this day's schedule; the Shift object includes any overrides.
        LocalDate workDate = dailypunchlist.get(0).getOriginaltimestamp().toLocalDate();
        DailySchedule daily = shift.getDailySchedule(workDate.getDayOfWeek());
        boolean dayOff = daily.getshiftstart().equals(daily.getshiftstop());

        int totalMinutes = 0;
        boolean lunchTaken = false;
        int longest = 0;
        Punch clockInPunch = null;

        for (Punch punch : dailypunchlist) {

            EventType punchType = punch.getPunchtype();

            if (punchType == EventType.CLOCK_IN) {
                if (clockInPunch == null) {
                    clockInPunch = punch;
                }
            }
            else if (punchType == EventType.CLOCK_OUT) {
                if (clockInPunch != null) {
                    LocalDateTime clockIn = clockInPunch.getAdjustedtimestamp();
                    LocalDateTime clockOut = punch.getAdjustedtimestamp();

                    if (clockIn != null && clockOut != null) {
                        long minutes = ChronoUnit.MINUTES.between(clockIn, clockOut);
                        if (minutes > 0) {
                            totalMinutes += (int) minutes;
                            longest = Math.max(longest, (int) minutes);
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

            if (first.getPunchtype() == EventType.CLOCK_OUT
                    && second.getPunchtype() == EventType.CLOCK_IN
                    && first.getAdjustedtimestamp() != null
                    && second.getAdjustedtimestamp() != null
                    && first.getAdjustedtimestamp().toLocalTime().equals(daily.getlunchstart())
                    && !second.getAdjustedtimestamp().toLocalTime().isBefore(daily.getlunchstop())) {
                lunchTaken = true;
                break;
            }
        }

        // No automatic lunch deduction on a day off or on the weekend.
        boolean weekend = workDate.getDayOfWeek().getValue() >= 6;
        if (!dayOff && !weekend && !lunchTaken
                && totalMinutes > daily.getlunchthreshold()
                && longest > daily.getlunchthreshold()) {
            totalMinutes -= daily.getlunchduration();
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

        // Monday-Friday may each have different hours or a day-off override.
        int scheduledMinutes = 0;
        for (int day = 1; day <= 5; day++) {
            DailySchedule daily = shift.getDailySchedule(DayOfWeek.of(day));
            if (!daily.getshiftstart().equals(daily.getshiftstop())) {
                scheduledMinutes += daily.getshiftduration() - daily.getlunchduration();
            }
        }

        if (scheduledMinutes <= 0) {
            throw new IllegalArgumentException("Scheduled minutes must be positive");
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
        for (Map.Entry<LocalDate, ArrayList<Punch>> entry : dailyPunches.entrySet()) {
            int dailyMinutes = calculateTotalMinutes(entry.getValue(), shift);
            accruedMinutes += dailyMinutes;
        }

        BigDecimal missedMinutes = BigDecimal.valueOf(
                scheduledMinutes - accruedMinutes);

        return missedMinutes.multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(scheduledMinutes), 2, RoundingMode.HALF_UP);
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
            jsonPunch.put("adjustmenttype", punch.getAdjustmenttype().toString());
            jsonPunch.put("terminalid", String.valueOf(punch.getTerminalid()));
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

        BigDecimal absenteeism = calculateAbsenteeism(punchlist, shift);

        json.put("absenteeism", absenteeism.toPlainString() + "%");
        json.put("totalminutes", totalMinutes);

        try {
            json.put("punchlist", Jsoner.deserialize(getPunchListAsJSON(punchlist)));
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }

        return Jsoner.serialize(json);
    }
}
