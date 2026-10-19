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
}