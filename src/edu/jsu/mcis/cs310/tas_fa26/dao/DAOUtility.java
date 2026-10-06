package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.time.temporal.ChronoUnit;

/**
 *
 * Utility class for DAOs. This is a final, non-constructable class containing
 * common DAO logic and other repeated and/or standardized code, refactored into
 * individual static methods.
 *
 */
public final class DAOUtility {
     private DAOUtility() {
    }

    /**
     * Calculates the total number of accrued minutes for a daily list
     * of already-adjusted punches.
     *
     * @param dailypunchlist list of punches for one day
     * @param shift employee shift
     * @return total accrued minutes
     */
    public static int calculateTotalMinutes(ArrayList<Punch> dailypunchlist,
            Shift shift) {

        if (dailypunchlist == null || dailypunchlist.isEmpty()
                || shift == null) {
            return 0;
        }

        int totalMinutes = 0;
        boolean lunchTaken = false;
        Punch clockInPunch = null;

        /*
         * Calculate worked time between valid CLOCK IN and CLOCK OUT
         * punch pairs.
         */
        for (Punch punch : dailypunchlist) {

            EventType punchType = punch.getPunchtype();

            if (punchType == EventType.CLOCK_IN) {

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

                /*
                 * A TIME OUT punch does not count toward accrued time.
                 * Discard the unmatched CLOCK IN.
                 */
                clockInPunch = null;
            }
        }

        /*
         * Determine whether the employee clocked out and back in
         * for the scheduled lunch period.
         */
        for (int i = 0; i < dailypunchlist.size() - 1; i++) {

            Punch first = dailypunchlist.get(i);
            Punch second = dailypunchlist.get(i + 1);

            if (first.getPunchtype() == EventType.CLOCK_OUT
                    && second.getPunchtype() == EventType.CLOCK_IN
                    && first.getAdjustedtimestamp() != null
                    && second.getAdjustedtimestamp() != null
                    && first.getAdjustedtimestamp().toLocalTime()
                            .equals(shift.getlunchstart())
                    && second.getAdjustedtimestamp().toLocalTime()
                            .equals(shift.getlunchstop())) {

                lunchTaken = true;
                break;
            }
        }

        /*
         * If the employee did not clock out for lunch and worked
         * MORE THAN the lunch threshold, deduct the lunch duration.
         */
        if (!lunchTaken
                && totalMinutes > shift.getlunchthreshold()) {

            totalMinutes -= shift.getlunchduration();
        }

        return Math.max(totalMinutes, 0);
    }

}