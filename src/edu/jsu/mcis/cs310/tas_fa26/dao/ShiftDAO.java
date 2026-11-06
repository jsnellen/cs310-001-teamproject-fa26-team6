package edu.jsu.mcis.cs310.tas_fa26.dao;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.util.HashMap;
import java.util.Map;
import java.sql.*;

/**
 * <p>Handles database operations for {@link Shift} objects.</p>
 * @author Mohammad Shazadul Hasan
 */
public class ShiftDAO {
    
    /**
     * <p>The SQL query used to find a shift by ID.</p>
     */
    private static final String QUERY_FIND =
        "SELECT s.id, s.description, d.shiftstart, d.shiftstop, "
        + "d.roundinterval, d.graceperiod, d.dockpenalty, "
        + "d.lunchstart, d.lunchstop, d.lunchthreshold "
        + "FROM shift AS s "
        + "JOIN dailyschedule AS d ON s.dailyscheduleid = d.id "
        + "WHERE s.id = ?";
    
    /**
     * <p>The SQL query used to find an employee's shift ID by badge ID.</p>
     */
    private static final String QUERY_FIND_BY_BADGE = "SELECT shiftid FROM employee WHERE badgeid = ?";
    
    /**
     * <p>The factory used to get database connections.</p>
     */
    private final DAOFactory daoFactory;
     
    /**
     * <p>Creates a ShiftDAO.</p>
     * @param daoFactory the factory used to get database connections
     */
    ShiftDAO(DAOFactory daoFactory){
        this.daoFactory = daoFactory;
    }
    
    /**
     * <p>Finds a shift by its ID.</p>
     * @param id the shift ID
     * @return the matching shift, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Shift find(int id) {
        Shift shift = null;
        
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Connection conn = daoFactory.getConnection();
            ps = conn.prepareStatement(QUERY_FIND);
            ps.setInt(1, id);

            rs = ps.executeQuery();
            if (rs.next()) {
                Map<String, String> data = new HashMap<>();

                data.put("id", rs.getString("id"));
                data.put("description", rs.getString("description"));
                data.put("shiftstart", rs.getString("shiftstart"));
                data.put("shiftstop", rs.getString("shiftstop"));
                data.put("roundinterval", rs.getString("roundinterval"));
                data.put("graceperiod", rs.getString("graceperiod"));
                data.put("dockpenalty", rs.getString("dockpenalty"));
                data.put("lunchstart", rs.getString("lunchstart"));
                data.put("lunchstop", rs.getString("lunchstop"));
                data.put("lunchthreshold", rs.getString("lunchthreshold"));

                shift = new Shift(data);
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

        return shift;
    }
    
    /**
     * <p>Finds the shift assigned to the employee with the given badge.</p>
     * @param badge the employee's badge
     * @return the employee's shift
     * @throws DAOException if a database error occurs
     */
    public Shift find(Badge badge) {
        int shiftid = 0;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Connection conn = daoFactory.getConnection();
            ps = conn.prepareStatement(QUERY_FIND_BY_BADGE);
            ps.setString(1, badge.getId());

            rs = ps.executeQuery();

            if (rs.next()) {
                shiftid = rs.getInt("shiftid");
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
        return find(shiftid);
    }

}
