package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import java.sql.*;

/**
 * <p> Handles database operations for {@link Badge} objects.</p>
 */
public class BadgeDAO {

    /**
     * <p>The SQL query used to find a badge by ID.</p>
     */
    private static final String QUERY_FIND = "SELECT * FROM badge WHERE id = ?";
    private static final String QUERY_CREATE = "INSERT INTO badge (id, description) VALUES (?, ?)";

    private static final String QUERY_UPDATE = "UPDATE badge SET description = ? WHERE id = ?";

    private static final String QUERY_DELETE = "DELETE FROM badge WHERE id = ?";

    /**
     * <p>The factory used to get database connections.</p>
     */
    private final DAOFactory daoFactory;

    /**
     * <p>Creates a BadgeDAO.</p>
     * @param daoFactory the factory used to get database connections
     */
    BadgeDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    /**
     * <p>Finds a badge by its ID.</p>
     * @param id the badge ID
     * @return the matching badge, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Badge find(String id) {

       try (Connection conn = daoFactory.getConnection()) {
           if (conn.isValid(0)) {
               try (PreparedStatement ps = conn.prepareStatement(QUERY_FIND)) {
                   ps.setString(1, id);
                   
                   try (ResultSet rs = ps.executeQuery()) {
                       if (rs.next()) {
                           return new Badge(id, rs.getString("description"));
                       }
                   }
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
            
        return null;

    }
    
    /**
    * Adds a badge to the database.
    * @param badge the badge to add
    * @return true if one row was inserted
    */
    public boolean create(Badge badge) {
        try (Connection conn = daoFactory.getConnection()) {
            if (conn.isValid(0)) {
                try (PreparedStatement ps = conn.prepareStatement(QUERY_CREATE)) {
                    ps.setString(1, badge.getId());
                    ps.setString(2, badge.getDescription());
                    return ps.executeUpdate() == 1;
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return false;
    }

    /**
     * Updates the description of an existing badge.
     * @param badge the badge with the updated description
     * @return true if one row was updated
     */
    public boolean update(Badge badge) {
        try (Connection conn = daoFactory.getConnection()) {
            if (conn.isValid(0)) {
                try (PreparedStatement ps = conn.prepareStatement(QUERY_UPDATE)) {
                    ps.setString(1, badge.getDescription());
                    ps.setString(2, badge.getId());
                    return ps.executeUpdate() == 1;
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return false;
    }
    
    /**
     * Deletes a badge by its ID
     * @param id the badge ID
     * @return true if one row was deleted
     */
    public boolean delete(String id) {
        try (Connection conn = daoFactory.getConnection()) {
            if (conn.isValid(0)) {
                try (PreparedStatement ps = conn.prepareStatement(QUERY_DELETE)) {
                    ps.setString(1, id);
                    return ps.executeUpdate() == 1;
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return false;
    }

}
