package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.io.IOException;
import java.io.Writer;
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
public class Employee implements Jsonable {

    /** <p>The unique ID of the employee.</p> */
    private final int id;
    /** <p>The employee's first name.</p> */
    private final String firstname;
    /** <p>The employee's middle name.</p> */
    private final String middlename;
    /** <p>The employee's last name.</p> */
    private final String lastname;
    /** <p>The date and time employee became active.</p> */
    private final LocalDateTime active;
    /** <p>The employee's badge.</p> */
    private final Badge badge;
    /** <p>The department the employee belongs to.</p> */
    private final Department department;
    /** <p>The employee's shift.</p> */
    private final Shift shift;
    /** <p>The employee's type (Full-time or Part-time).</p> */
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

    /** @return the employee ID */
    public int getId() {
        return id;
    }

    /** @return the first name */
    public String getFirstname() {
        return firstname;
    }

    /** @return the middle name */
    public String getMiddlename() {
        return middlename;
    }

    /** @return the last name */
    public String getLastname() {
        return lastname;
    }

    /** @return the active date and time */
    public LocalDateTime getActive() {
        return active;
    }

    /** @return the employee's badge */
    public Badge getBadge() {
        return badge;
    }

    /** @return the department */
    public Department getDepartment() {
        return department;
    }

    /** @return the shift */
    public Shift getShift() {
        return shift;
    }

    /** @return the employee type */
    public EmployeeType getEmployeeType() {
        return employeetype;
    }

    /** Returns this employee and its related objects as JSON. */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /** Writes JSON, including nested badge, department and shift. */
    @Override
    public void toJson(Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    private JsonObject toJsonObject() {
        JsonObject json = new JsonObject();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MM/dd/yyyy");
        json.put("id", id);
        json.put("firstname", firstname);
        json.put("middlename", middlename);
        json.put("lastname", lastname);
        json.put("employeetype", employeetype == null ? null : employeetype.toString());
        json.put("active", active == null ? null : active.format(format));
        // The current model has no inactive date field.
        json.put("inactive", null);
        json.put("badge", badge);
        json.put("department", department);
        json.put("shift", shift);
        return json;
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
