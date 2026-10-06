/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Shift;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * Handles database operations for Employee objects.
 * @author Gaurav Duwedi 
 */
public class EmployeeDAO {

    // Find an employee using the employee's numeric ID.
    private static final String QUERY_FIND_BY_ID =
            "SELECT * FROM employee WHERE id = ?";

    // Find an employee ID using the employee's badge ID.
    private static final String QUERY_FIND_BY_BADGE =
            "SELECT id FROM employee WHERE badgeid = ?";

    private final DAOFactory daoFactory;

    /**
     * Creates an EmployeeDAO using the same DAOFactory
     * used by the rest of the project.
     */
    EmployeeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * Finds and returns an Employee using a numeric employee ID.
     *
     * @param id employee ID
     * @return Employee object if found, otherwise null
     */
    public Employee find(int id) {

        Employee employee = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_BY_ID);
                ps.setInt(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    if (rs.next()) {

                        /*
                         * Read the employee's basic information
                         * directly from the employee table.
                         */
                        String firstname =
                                rs.getString("firstname");

                        String middlename =
                                rs.getString("middlename");

                        String lastname =
                                rs.getString("lastname");

                        /*
                         * These values connect the employee
                         * to related tables in the database.
                         */
                        String badgeid =
                                rs.getString("badgeid");

                        int departmentid =
                                rs.getInt("departmentid");

                        int shiftid =
                                rs.getInt("shiftid");

                        int employeetypeid =
                                rs.getInt("employeetypeid");

                        /*
                         * The active field is stored as a TIMESTAMP
                         * in MySQL. Convert it to LocalDateTime.
                         */
                        Timestamp activeTimestamp =
                                rs.getTimestamp("active");

                        LocalDateTime active =
                                activeTimestamp.toLocalDateTime();

                        /*
                         * Use the existing DAO classes to create
                         * the related model objects.
                         */
                        Badge badge =
                                daoFactory
                                        .getBadgeDAO()
                                        .find(badgeid);

                        Department department =
                                daoFactory
                                        .getDepartmentDAO()
                                        .find(departmentid);

                        Shift shift =
                                daoFactory
                                        .getShiftDAO()
                                        .find(shiftid);

                        /*
                         * Convert the numeric employee type
                         * into the EmployeeType enum.
                         */
                        EmployeeType employeetype =
                                getEmployeeType(employeetypeid);

                        /*
                         * Build the final Employee object 
                         *                          */
                        employee = new Employee(
                                id,
                                firstname,
                                middlename,
                                lastname,
                                active,
                                badge,
                                department,
                                shift,
                                employeetype
                        );

                    }

                }

            }

        }
        catch (SQLException e) {

            throw new DAOException(e.getMessage());

        }
        finally {

            /*
             * Always close the ResultSet and PreparedStatement
             * after the database operation is complete.
             */
            if (rs != null) {

                try {

                    rs.close();

                }
                catch (SQLException e) {

                    throw new DAOException(e.getMessage());

                }

            }

            if (ps != null) {

                try {

                    ps.close();

                }
                catch (SQLException e) {

                    throw new DAOException(e.getMessage());

                }

            }

        }

        return employee;

    }

    /**
     * Finds and returns an Employee using a Badge object.
     *
     * 
     */
    public Employee find(Badge badge) {

        int employeeid = -1;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);

                ps.setString(1, badge.getId());

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    if (rs.next()) {

                        employeeid =
                                rs.getInt("id");

                    }

                }

            }

        }
        catch (SQLException e) {

            throw new DAOException(e.getMessage());

        }
        finally {

            if (rs != null) {

                try {

                    rs.close();

                }
                catch (SQLException e) {

                    throw new DAOException(e.getMessage());

                }

            }

            if (ps != null) {

                try {

                    ps.close();

                }
                catch (SQLException e) {

                    throw new DAOException(e.getMessage());

                }

            }

        }

        /*
         * Reuse find(int), as required by the assignment.
         */
        if (employeeid != -1) {

            return find(employeeid);

        }

        return null;

    }

    /**
     * Converts the numeric employee type stored in MySQL
     * into the EmployeeType enum used by Java.
     *
     * Database values verified:
     * 0 = Temporary / Part-Time
     * 1 = Full-Time
     */
    private EmployeeType getEmployeeType(int id) {

        switch (id) {

            case 0:
                return EmployeeType.PART_TIME;

            case 1:
                return EmployeeType.FULL_TIME;

            default:
                throw new IllegalArgumentException(
                        "Invalid employee type ID: " + id
                );

        }

    }

}

