package edu.jsu.mcis.cs310.tas_fa26.dao;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Shift;
import java.util.HashMap;
import java.util.Map;
import java.sql.*;

/**
 *
 * @author Mohammad Shazadul Hasan
 */
public class ShiftDAO {
    private static final String QUERY_FIND =
        "SELECT id, description, shiftstart, shiftstop, roundinterval, graceperiod, dockpenalty, lunchstart, lunchstop, lunchthreshold FROM shift WHERE id = ?";
    private static final String QUERY_FIND_BY_BADGE = "SELECT shiftid FROM employee WHERE badgeid = ?";
    
    private final DAOFactory daoFactory;
     
    ShiftDAO(DAOFactory daoFactory){
        this.daoFactory = daoFactory;
    }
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
