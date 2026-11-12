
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
 *
 * @author Gaurav Duwedi
 */
public class EmployeeDAO {

    private static final String QUERY_FIND_BY_ID =
            "SELECT * FROM employee WHERE id = ?";

    private static final String QUERY_FIND_BY_BADGE =
            "SELECT id FROM employee WHERE badgeid = ?";

    private static final String QUERY_CREATE =
            "INSERT INTO employee " +
            "(firstname, middlename, lastname, active, inactive, " +
            "badgeid, departmentid, shiftid, employeetypeid) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String QUERY_UPDATE =
            "UPDATE employee SET " +
            "firstname = ?, " +
            "middlename = ?, " +
            "lastname = ?, " +
            "active = ?, " +
            "inactive = ?, " +
            "badgeid = ?, " +
            "departmentid = ?, " +
            "shiftid = ?, " +
            "employeetypeid = ? " +
            "WHERE id = ?";

    private static final String QUERY_DELETE =
            "DELETE FROM employee WHERE id = ?";

    private final DAOFactory daoFactory;

    /**
     * Creates an EmployeeDAO.
     *
     * @param daoFactory database connection factory
     */
    EmployeeDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Finds an employee using the employee ID.
     *
     * @param id employee ID
     * @return matching employee or null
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

                        String firstname =
                                rs.getString("firstname");

                        String middlename =
                                rs.getString("middlename");

                        String lastname =
                                rs.getString("lastname");

                        String badgeid =
                                rs.getString("badgeid");

                        int departmentid =
                                rs.getInt("departmentid");

                        int shiftid =
                                rs.getInt("shiftid");

                        int employeetypeid =
                                rs.getInt("employeetypeid");

                        Timestamp activeTimestamp =
                                rs.getTimestamp("active");

                        Timestamp inactiveTimestamp =
                                rs.getTimestamp("inactive");

                        LocalDateTime active =
                                activeTimestamp == null
                                ? null
                                : activeTimestamp.toLocalDateTime();

                        LocalDateTime inactive =
                                inactiveTimestamp == null
                                ? null
                                : inactiveTimestamp.toLocalDateTime();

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

                        EmployeeType employeetype =
                                getEmployeeType(employeetypeid);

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

                        employee.setInactive(inactive);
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

        return employee;
    }

    /**
     * Finds an employee using the employee's badge.
     *
     * @param badge employee badge
     * @return matching employee or null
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
                        employeeid = rs.getInt("id");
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

        if (employeeid != -1) {
            return find(employeeid);
        }

        return null;
    }

    /**
     * Inserts a new employee into the database.
     *
     * @param employee employee to create
     * @return generated employee ID or null if insertion fails
     */
    public Integer create(Employee employee) {

        if (employee == null) {
            return null;
        }

        try {

            Connection conn = daoFactory.getConnection();

            if (!conn.isValid(0)) {
                return null;
            }

            try (PreparedStatement ps =
                    conn.prepareStatement(
                            QUERY_CREATE,
                            Statement.RETURN_GENERATED_KEYS)) {

                setEmployeeParameters(ps, employee);

                int rows = ps.executeUpdate();

                if (rows == 1) {

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (keys.next()) {
                            return keys.getInt(1);
                        }
                    }
                }
            }

        }
        catch (SQLIntegrityConstraintViolationException e) {
            return null;
        }
        catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return null;
    }

    /**
     * Updates an existing employee record.
     *
     * @param employee employee containing updated information
     * @return true if exactly one employee was updated
     */
    public boolean update(Employee employee) {

        if (employee == null) {
            return false;
        }

        try {

            Connection conn = daoFactory.getConnection();

            if (!conn.isValid(0)) {
                return false;
            }

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_UPDATE)) {

                setEmployeeParameters(ps, employee);

                ps.setInt(10, employee.getId());

                int rows = ps.executeUpdate();

                return rows == 1;
            }

        }
        catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
        catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }

    /**
     * Deletes an employee using their ID.
     *
     * @param id employee ID
     * @return true if exactly one employee was deleted
     */
    public boolean delete(int id) {

        try {

            Connection conn = daoFactory.getConnection();

            if (!conn.isValid(0)) {
                return false;
            }

            try (PreparedStatement ps =
                    conn.prepareStatement(QUERY_DELETE)) {

                ps.setInt(1, id);

                int rows = ps.executeUpdate();

                return rows == 1;
            }

        }
        catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
        catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }

    /**
     * Sets the employee fields used for INSERT and UPDATE.
     *
     * @param ps prepared statement
     * @param employee employee information
     * @throws SQLException if a database error occurs
     */
    private void setEmployeeParameters(
            PreparedStatement ps,
            Employee employee) throws SQLException {

        ps.setString(1, employee.getFirstname());
        ps.setString(2, employee.getMiddlename());
        ps.setString(3, employee.getLastname());

        LocalDateTime active = employee.getActive();

        if (active != null) {
            ps.setTimestamp(4, Timestamp.valueOf(active));
        }
        else {
            ps.setNull(4, Types.TIMESTAMP);
        }

        LocalDateTime inactive = employee.getInactive();

        if (inactive != null) {
            ps.setTimestamp(5, Timestamp.valueOf(inactive));
        }
        else {
            ps.setNull(5, Types.TIMESTAMP);
        }

        ps.setString(6, employee.getBadge().getId());

        ps.setInt(7, employee.getDepartment().getId());

        ps.setInt(8, employee.getShift().getid());

        ps.setInt(
                9,
                getEmployeeTypeId(employee.getEmployeeType())
        );
    }

    /**
     * Converts a database employee type ID to EmployeeType.
     *
     * @param id employee type ID
     * @return matching employee type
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

    /**
     * Converts an EmployeeType to its database ID.
     *
     * @param type employee type
     * @return database employee type ID
     */
    private int getEmployeeTypeId(EmployeeType type) {

        if (type == EmployeeType.PART_TIME) {
            return 0;
        }

        if (type == EmployeeType.FULL_TIME) {
            return 1;
        }

        throw new IllegalArgumentException(
                "Invalid employee type: " + type
        );
    }
}
