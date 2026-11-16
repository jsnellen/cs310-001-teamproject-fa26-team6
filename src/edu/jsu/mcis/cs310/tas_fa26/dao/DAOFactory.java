package edu.jsu.mcis.cs310.tas_fa26.dao;

import java.sql.*;

/**
 * <p>Creates DAO objects and provides them with database connections.</p>
 * @author Dhanraj Sah, Mohammad Shazadul Hasan, Kunal Khadka, Gaurav Duwedi, Jamal Stone
 */

public final class DAOFactory {

    /**
     * <p>The property key for the database URL.</p>
     */
    private static final String PROPERTY_URL = "url";
    
    /**
     * <p>The property key for the database username.</p>
     */
    private static final String PROPERTY_USERNAME = "username";
    
    /**
     * <p>The property key for the database password.</p>
     */
    private static final String PROPERTY_PASSWORD = "password";

    /**
     * <p>The URL of the database.</p>
     * <p>The username used to connect to the database.</p>
     * <p>The password used to connect to the database.</p>
     */
    private final String url, username, password;
    

    /**
     * <p>Creates a factory using the database settings stored under the
     * given prefix in the properties file.</p>
     * @param prefix the prefix of the property keys, such as "tas.jdbc"
     */
    public DAOFactory(String prefix) {

        DAOProperties properties = new DAOProperties(prefix);

        this.url = properties.getProperty(PROPERTY_URL);
        this.username = properties.getProperty(PROPERTY_USERNAME);
        this.password = properties.getProperty(PROPERTY_PASSWORD);

    }

    /**
     * <p>Opens a new connection to the database.</p>
     * @return a database connection
     * @throws DAOException if the connection cannot be made
     */
    Connection getConnection() {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
    }

    /**
     * <p>Creates a {@link BadgeDAO}.</p>
     * @return a new BadgeDAO
     */
    public BadgeDAO getBadgeDAO() {
        return new BadgeDAO(this);
    }
    
    /**
     * <p>Creates a {@link DepartmentDAO}.</p>
     * @return a new DepartmentDAO
     */
    public DepartmentDAO getDepartmentDAO() {
        return new DepartmentDAO(this);
    }

    /**
     * <p>Creates a {@link ShiftDAO}.</p>
     * @return a new ShiftDAO
     */
    public ShiftDAO getShiftDAO() {
        return new ShiftDAO(this);
    }

    /**
     * <p>Creates a {@link PunchDAO}.</p>
     * @return a new PunchDAO
     */
    public PunchDAO getPunchDAO() {
        return new PunchDAO(this);
    }
    
    /**
     * <p>Creates an {@link EmployeeDAO}.</p>
     * @return a new EmployeeDAO
     */
    public EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAO(this);
    }
    // new gettter for absenteeism addition
    /**
     * <p>Creates an {@link AbsenteeismDAO}.</p>
     * @return a new AbsenteeismDAO
     */
    public AbsenteeismDAO getAbsenteeismDAO() {
        return new AbsenteeismDAO(this);
    }
    
    // getter for ReportDAO
     /**
     * <p>Creates an {@link ReportDAO}.</p>
     * @return a new ReportDAO
     */
    public ReportDAO getReportDAO() {
        return new ReportDAO(this);
    }

}
