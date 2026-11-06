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

        Badge badge = null;

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {

            Connection conn = daoFactory.getConnection();

            if (conn.isValid(0)) {

                ps = conn.prepareStatement(QUERY_FIND);
                ps.setString(1, id);

                boolean hasresults = ps.execute();

                if (hasresults) {

                    rs = ps.getResultSet();

                    while (rs.next()) {

                        String description = rs.getString("description");
                        badge = new Badge(id, description);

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

        return badge;

    }
        public boolean create(Badge badge) {
        boolean result = false;
        try {
            Connection conn = daoFactory.getConnection();
            if (conn.isValid(0)) {
                PreparedStatement ps = conn.prepareStatement(QUERY_CREATE);

                ps.setString(1, badge.getId());
                ps.setString(2, badge.getDescription());

                int rows = ps.executeUpdate();

                result = (rows == 1);

                ps.close();
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        return result;
    }
    public boolean update(Badge badge) {
        boolean result = false;
        try {
            Connection conn = daoFactory.getConnection();
            if (conn.isValid(0)) {
                PreparedStatement ps = conn.prepareStatement(QUERY_UPDATE);

                ps.setString(1, badge.getDescription());
                ps.setString(2, badge.getId());

                int rows = ps.executeUpdate();

                result = (rows == 1);

                ps.close();
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        return result;
    }
    public boolean delete(String id) {

    boolean result = false;

    try {
            Connection conn = daoFactory.getConnection();
            if (conn.isValid(0)) {
                PreparedStatement ps = conn.prepareStatement(QUERY_DELETE);

                ps.setString(1, id);

                int rows = ps.executeUpdate();

                result = (rows == 1);

                ps.close();
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        return result;
    }

}
