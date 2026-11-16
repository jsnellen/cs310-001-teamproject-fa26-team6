
package edu.jsu.mcis.cs310.tas_fa26;

import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsonable;
import com.github.cliftonlabs.json_simple.Jsoner;

import java.io.IOException;
import java.io.Writer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Represents an employee in the Time and Attendance System.
 *
 * Each Employee contains personal information along with
 * the related Badge, Department, Shift, and EmployeeType.
 *
 * @author Duwedi Gaurav
 */
public class Employee implements Jsonable {

    private final int id;

    private String firstname;
    private String middlename;
    private String lastname;

    private LocalDateTime active;
    private LocalDateTime inactive;

    private Badge badge;
    private Department department;
    private Shift shift;
    private EmployeeType employeetype;

    /**
     * Creates an Employee object from database information.
     *
     * @param id employee ID
     * @param firstname first name
     * @param middlename middle name
     * @param lastname last name
     * @param active activation date
     * @param badge employee badge
     * @param department employee department
     * @param shift employee shift
     * @param employeetype employee type
     */
    public Employee(
            int id,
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
        this.inactive = null;

        this.badge = badge;
        this.department = department;
        this.shift = shift;
        this.employeetype = employeetype;
    }

    /**
     * Creates a new Employee from a collection of parameters.
     * Used when creating a new employee for the database.
     *
     * @param params employee information
     */
    public Employee(Map<String, Object> params) {

        this(
                0,
                (String) params.get("firstname"),
                (String) params.get("middlename"),
                (String) params.get("lastname"),
                (LocalDateTime) params.get("active"),
                (Badge) params.get("badge"),
                (Department) params.get("department"),
                (Shift) params.get("shift"),
                (EmployeeType) params.get("employeetype")
        );

        this.inactive =
                (LocalDateTime) params.get("inactive");
    }

    // Employee getters

    public int getId() {
        return id;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getMiddlename() {
        return middlename;
    }

    public String getLastname() {
        return lastname;
    }

    public LocalDateTime getActive() {
        return active;
    }

    public LocalDateTime getInactive() {
        return inactive;
    }

    public Badge getBadge() {
        return badge;
    }

    public Department getDepartment() {
        return department;
    }

    public Shift getShift() {
        return shift;
    }

    public EmployeeType getEmployeeType() {
        return employeetype;
    }

    // Employee setters

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public void setMiddlename(String middlename) {
        this.middlename = middlename;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public void setActive(LocalDateTime active) {
        this.active = active;
    }

    public void setInactive(LocalDateTime inactive) {
        this.inactive = inactive;
    }

    public void setBadge(Badge badge) {
        this.badge = badge;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public void setShift(Shift shift) {
        this.shift = shift;
    }

    public void setEmployeetype(EmployeeType employeetype) {
        this.employeetype = employeetype;
    }

    /**
     * Returns the employee information in JSON format.
     *
     * @return employee JSON string
     */
    @Override
    public String toJson() {
        return Jsoner.serialize(toJsonObject());
    }

    /**
     * Writes employee information as JSON.
     *
     * @param writable destination writer
     * @throws IOException if writing fails
     */
    @Override
    public void toJson(Writer writable) throws IOException {
        toJsonObject().toJson(writable);
    }

    /**
     * Creates a JsonObject containing employee information.
     *
     * @return employee JsonObject
     */
    private JsonObject toJsonObject() {

        JsonObject json = new JsonObject();

        DateTimeFormatter format =
                DateTimeFormatter.ofPattern("MM/dd/yyyy");

        json.put("id", id);
        json.put("firstname", firstname);
        json.put("middlename", middlename);
        json.put("lastname", lastname);

        json.put(
                "employeetype",
                employeetype == null
                        ? null
                        : employeetype.toString()
        );

        json.put(
                "active",
                active == null
                        ? null
                        : active.format(format)
        );

        json.put(
                "inactive",
                inactive == null
                        ? null
                        : inactive.format(format)
        );

        json.put("badge", badge);
        json.put("department", department);
        json.put("shift", shift);

        return json;
    }

    /**
     * Returns employee information as a formatted string.
     *
     * @return formatted employee information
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
