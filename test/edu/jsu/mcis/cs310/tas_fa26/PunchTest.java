/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit3TestClass.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import junit.framework.TestCase;

/**
 *
 * @author swagm
 */
public class PunchTest extends TestCase {
    
    public PunchTest(String testName) {
        super(testName);
    }
    
    @Override
    protected void setUp() throws Exception {
        super.setUp();
    }
    
    @Override
    protected void tearDown() throws Exception {
        super.tearDown();
    }

    /**
     * Test of getId method, of class Punch.
     */
    public void testGetId() {
        System.out.println("getId");
        Punch instance = null;
        int expResult = 0;
        int result = instance.getId();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getTerminalid method, of class Punch.
     */
    public void testGetTerminalid() {
        System.out.println("getTerminalid");
        Punch instance = null;
        int expResult = 0;
        int result = instance.getTerminalid();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getBadge method, of class Punch.
     */
    public void testGetBadge() {
        System.out.println("getBadge");
        Punch instance = null;
        Badge expResult = null;
        Badge result = instance.getBadge();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getOriginaltimestamp method, of class Punch.
     */
    public void testGetOriginaltimestamp() {
        System.out.println("getOriginaltimestamp");
        Punch instance = null;
        LocalDateTime expResult = null;
        LocalDateTime result = instance.getOriginaltimestamp();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getPunchtype method, of class Punch.
     */
    public void testGetPunchtype() {
        System.out.println("getPunchtype");
        Punch instance = null;
        EventType expResult = null;
        EventType result = instance.getPunchtype();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAdjustedtimestamp method, of class Punch.
     */
    public void testGetAdjustedtimestamp() {
        System.out.println("getAdjustedtimestamp");
        Punch instance = null;
        LocalDateTime expResult = null;
        LocalDateTime result = instance.getAdjustedtimestamp();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getAdjustmenttype method, of class Punch.
     */
    public void testGetAdjustmenttype() {
        System.out.println("getAdjustmenttype");
        Punch instance = null;
        PunchAdjustmentType expResult = null;
        PunchAdjustmentType result = instance.getAdjustmenttype();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of adjust method, of class Punch.
     */
    public void testAdjust() {
        System.out.println("adjust");
        Shift shift = null;
        Punch instance = null;
        instance.adjust(shift);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of printAdjusted method, of class Punch.
     */
    public void testPrintAdjusted() {
        System.out.println("printAdjusted");
        Punch instance = null;
        String expResult = "";
        String result = instance.printAdjusted();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of printOriginal method, of class Punch.
     */
    public void testPrintOriginal() {
        System.out.println("printOriginal");
        Punch instance = null;
        String expResult = "";
        String result = instance.printOriginal();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of toString method, of class Punch.
     */
    public void testToString() {
        System.out.println("toString");
        Punch instance = null;
        String expResult = "";
        String result = instance.toString();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
