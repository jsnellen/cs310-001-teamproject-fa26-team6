package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Department;
import java.sql.*;

/**
 * <p>Handles database operations for {@link Department} objects.</p>
 * @author kunal
 */

public class DepartmentDAO {
    
    // variables
    /**
     * <p>The SQL query used to find a department by ID.</p>
     */
    private static final String QUERY_FIND = "SELECT * FROM department WHERE id = ?";
    
    /**
     * <p>The factory used to get database connections.</p>
     */
    private final DAOFactory daoFactory;
    
    // constructor
    /**
     * <p>Creates a DepartmentDAO.</p>
     * @param daoFactory the factory used to get database connections
     */
    DepartmentDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
    
    // find department
    /**
     * <p>Finds a department by its ID.</p>
     * @param id the department ID
     * @return the matching department, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Department find(int id) {
        
        Department department = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try {
            Connection conn = daoFactory.getConnection();
            
            if (conn.isValid(0)) {
                
                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, id);
                
                boolean hasresult = ps.execute();
                
                if (hasresult) {
                    rs = ps.getResultSet();
                    
                    while (rs.next()) {
                        String description = rs.getString("description");
                        int terminalid = rs.getInt("terminalid");
                        department = new Department(id, description, terminalid);
                    }
                }
            }
            
        } catch (SQLException e) {
            
            throw new DAOException(e.getMessage());
            
        } finally {
            
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }
            
            if (ps != null) {
                
                try {
                    ps.close();
                    
                } catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
                        
            }
        }
        return department;
    }
}
