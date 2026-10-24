package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter; 

/**
 * <p>Represents an employee in the Time and Attendance System.</p>
 *
 * Each Employee object contains the employee's personal information
 * along with the related Badge, Department, Shift, and EmployeeType.
 *
 * @author Duwedi Gaurav 
 */
public class Employee {

    /**
     * <p>The unique ID of the employee.</p>
     */
    private final int id;

    /**
     * <p>The employee's first name.</p>
     */
    private final String firstname;
    
    /**
     * <p>The employee's middle name.</p>
     */
    private final String middlename;
    
    /**
     * <p>The employee's last name.</p>
     */
    private final String lastname;

    /**
     * <p>The date and time employee became active.</p>
     */
    private final LocalDateTime active;

    /**
     * <p>The employee's badge.</p>
     */
    private final Badge badge;
    
    /**
     * <p>The department the employee belongs to.</p>
     */
    private final Department department;
    
    /**
     * <p>The employee's shift.</p>
     */
    private final Shift shift;

    /**
     * <p>The employee's type (Full-time or Part-time).</p>
     */
    private final EmployeeType employeetype;

    /**
     * <p>Creates an Employee object using information retrieved
     * from the employee table in the database.</p>
     * @param id the employee ID
     * @param firstname the first name
     * @param middlename the middle name
     * @param lastname the last name
     * @param active the date and time the employee became active
     * @param badge the employee's badge
     * @param department the employee's department
     * @param shift the employee's shift
     * @param employeetype the employee's type
     */
    public Employee(int id,
                    String firstname,
                    String middlename,
                    String lastname,
                    LocalDateTime active,
                    Badge badge,
                    Department department,
                    Shift shift,
                    EmployeeType employeetype) {

        this.id = id;
        this.firstname = firstname;
        this.middlename = middlename;
        this.lastname = lastname;
        this.active = active;
        this.badge = badge;
        this.department = department;
        this.shift = shift;
        this.employeetype = employeetype;
    }

    /**
     * <p>Gets the employee ID.</p>
     * @return the employee ID
     */
    public int getId() {
        return id;
    }

    /**
     * <p>Gets the first name.</p>
     * @return the first name
     */
    public String getFirstname() {
        return firstname;
    }

    /**
     * <p>Gets the middle name.</p>
     * @return the middle name
     */
    public String getMiddlename() {
        return middlename;
    }

    /**
     * <p>Gets the last name.</p>
     * @return the last name
     */
    public String getLastname() {
        return lastname;
    }

    /**
     * <p>Gets the date and time the employee became active.</p>
     * @return the active date and time
     */
    public LocalDateTime getActive() {
        return active;
    }

    /**
     * <p>Gets the employee's badge.</p>
     * @return the badge
     */
    public Badge getBadge() {
        return badge;
    }

    /**
     * <p>Gets the employee's department.</p>
     * @return the department
     */
    public Department getDepartment() {
        return department;
    }

    /**
     * <p>Gets the employee's shift.</p>
     * @return the shift
     */
    public Shift getShift() {
        return shift;
    }

    /**
     * <p>Gets the employee's type.</p>
     * @return the employee type
     */
    public EmployeeType getEmployeeType() {
        return employeetype;
    }

    /**
     * <p>Formats the Employee exactly as required by EmployeeFindTest.
     * and Returns the employee's ID, name, badge ID, type, department,
     * and active date as a string.</p>
     * @return the formatted string
     */
    @Override
    public String toString() {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        return String.format(
                "ID #%d: %s (#%s), Type: %s, Department: %s, Active: %s",
                id,
                badge.getDescription(),
                badge.getId(),
                employeetype,
                department.getDescription(),
                active.format(formatter)
        );
    }
}