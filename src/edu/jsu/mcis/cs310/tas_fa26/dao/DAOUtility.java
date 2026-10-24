package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.*;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.TreeMap;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;


public final class DAOUtility {
     private DAOUtility() {
    }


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

        for (Map.Entry<LocalDate, ArrayList<Punch>> entry
        : dailyPunches.entrySet()) {

        int dailyMinutes = calculateTotalMinutes(entry.getValue(), shift);

    accruedMinutes += dailyMinutes;
    }
        BigDecimal missedMinutes = BigDecimal.valueOf(
                scheduledMinutes - accruedMinutes);

        return missedMinutes.multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(scheduledMinutes),2,RoundingMode.HALF_UP);
    }

public static String getPunchListAsJSON(ArrayList<Punch> punchlist) {

    // Store the punches in their original order
    ArrayList<HashMap<String, String>> punches = new ArrayList<>();

    // Format timestamps to match the expected JSON
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
            "EEE MM/dd/yyyy HH:mm:ss", Locale.ENGLISH);

    // Convert each punch into a HashMap
    for (Punch punch : punchlist) {

        HashMap<String, String> punchData = new HashMap<>();

        punchData.put("id",
                String.valueOf(punch.getId()));

        punchData.put("terminalid",
                String.valueOf(punch.getTerminalid()));

        punchData.put("badgeid",
                punch.getBadge().getId());

        punchData.put("originaltimestamp",
                punch.getOriginaltimestamp()
                        .format(formatter)
                        .toUpperCase(Locale.ENGLISH));

        punchData.put("adjustedtimestamp",
                punch.getAdjustedtimestamp()
                        .format(formatter)
                        .toUpperCase(Locale.ENGLISH));

        punchData.put("punchtype",
                punch.getPunchtype().toString());

        punchData.put("adjustmenttype",
                punch.getAdjustmenttype().toString());

        punches.add(punchData);
    }

    // Return the JSON array as a String
    return Jsoner.serialize(punches);
}

public static String getPunchListPlusTotalsAsJSON(
        ArrayList<Punch> punchlist, Shift shift) {

    // Create the main JSON structure
    HashMap<String, Object> json = new HashMap<>();

    // Store individual punches in their original order
    ArrayList<HashMap<String, String>> punches = new ArrayList<>();

    // Format timestamps for the JSON output
    DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern(
                    "EEE MM/dd/yyyy HH:mm:ss", Locale.ENGLISH);

    // Group punches by date to calculate daily working minutes
    Map<LocalDate, ArrayList<Punch>> dailyPunches = new TreeMap<>();

    for (Punch punch : punchlist) {

        // Create a map for each punch
        HashMap<String, String> punchData = new HashMap<>();

        punchData.put("id",
                String.valueOf(punch.getId()));

        punchData.put("terminalid",
                String.valueOf(punch.getTerminalid()));

        punchData.put("badgeid",
                punch.getBadge().getId());

        punchData.put("originaltimestamp",
                punch.getOriginaltimestamp()
                        .format(formatter)
                        .toUpperCase(Locale.ENGLISH));

        punchData.put("adjustedtimestamp",
                punch.getAdjustedtimestamp()
                        .format(formatter)
                        .toUpperCase(Locale.ENGLISH));

        punchData.put("punchtype",
                punch.getPunchtype().toString());

        punchData.put("adjustmenttype",
                punch.getAdjustmenttype().toString());

        // Add the punch to the JSON list
        punches.add(punchData);

        // Group punches by their adjusted dates
        LocalDate date =
                punch.getAdjustedtimestamp().toLocalDate();

        dailyPunches.computeIfAbsent(
                date, key -> new ArrayList<>()).add(punch);
    }

    // Calculate total minutes for the pay period
    int totalMinutes = 0;

    for (ArrayList<Punch> dailyList : dailyPunches.values()) {
        totalMinutes += calculateTotalMinutes(dailyList, shift);
    }

    // Calculate absenteeism percentage
    BigDecimal absenteeism =
            calculateAbsenteeism(punchlist, shift);

    String absenteeismText =
            absenteeism.setScale(2, RoundingMode.HALF_UP)
                    .toPlainString() + "%";

    // Populate the main JSON object
    json.put("punchlist", punches);
    json.put("totalminutes", totalMinutes);
    json.put("absenteeism", absenteeismText);

    // Convert the entire structure to a JSON string
    return Jsoner.serialize(json);
}
}