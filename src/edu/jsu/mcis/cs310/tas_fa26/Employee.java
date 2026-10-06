/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter; 

/**
 * Represents an employee in the Time and Attendance System.
 *
 * Each Employee object contains the employee's personal information
 * along with the related Badge, Department, Shift, and EmployeeType.
 *
 * Duwedi Gaurav 
 */
public class Employee {

    private final int id;

    private final String firstname;
    private final String middlename;
    private final String lastname;

    private final LocalDateTime active;

    private final Badge badge;
    private final Department department;
    private final Shift shift;

    private final EmployeeType employeetype;

    /**
     * Creates an Employee object using information retrieved
     * from the employee table in the database.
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

    /**
     * Formats the Employee exactly as required by EmployeeFindTest.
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