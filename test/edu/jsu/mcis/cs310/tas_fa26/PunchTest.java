package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import junit.framework.TestCase;

public class PunchTest extends TestCase {

    public PunchTest(String testName) {
        super(testName);
    }

    public void testGetters() {
        Badge badge = new Badge("021890C0", "Test Badge");
        LocalDateTime timestamp =LocalDateTime.of(2026, 10, 23, 20, 54, 29);

        Punch punch = new Punch(1, 103, badge, timestamp, EventType.CLOCK_IN);

        assertEquals(1, punch.getId());
        assertEquals(103, punch.getTerminalid());
        assertEquals(badge, punch.getBadge());
        assertEquals(timestamp, punch.getOriginaltimestamp());
        assertEquals(EventType.CLOCK_IN, punch.getPunchtype());
    }
}