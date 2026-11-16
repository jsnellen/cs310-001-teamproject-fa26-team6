package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.*;
import java.sql.*;

/**
 *
 * @author Jamal Stone
 */

public class ReportDAO {

    private final DAOFactory daoFactory;

    ReportDAO(DAOFactory daoFactory) {

        this.daoFactory = daoFactory;

    }

    public String getBadgeSummary(Integer departmentid) {

        JsonArray report = new JsonArray();
        PreparedStatement ps = null;
        ResultSet rs = null;
        
        try { 
            Connection conn = daoFactory.getConnection();
            
            
            String sql = 
                    "SELECT b.id AS badgeid, " +
                    "b.description AS name, " +
                    "d.description AS department, " +
                    "et.description AS type " +
                    "FROM badge b " +
                    "JOIN employee e ON b.id = e.badgeid " +
                    "JOIN department d ON e.departmentid = d.id " +
                    "JOIN employeetype et ON e.employeetypeid = et.id ";
            
            if (departmentid != null) {
                sql += "WHERE e.departmentid = ? ";
            }
            
            sql += "ORDER BY e.lastname, e.firstname, e.middlename";
            
            System.out.println(sql);
            ps = conn.prepareStatement(sql);
            
            if (departmentid != null) {
                ps.setInt(1, departmentid);
            }
            
            rs = ps.executeQuery();
            
            while (rs.next()) {
                JsonObject row = new JsonObject();
                
                row.put("badgeid", rs.getString("badgeid"));
                row.put("name", rs.getString("name"));
                row.put("department", rs.getString("department"));
                row.put("type", rs.getString("type"));
                
                report.add(row);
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
    }

        return Jsoner.serialize(report);

    }
   

    /**
     *
     * @param departmentid
     * @return
     */
    
    public String getEmployeeSummary(Integer departmentid) {

    JsonArray report = new JsonArray();

    PreparedStatement ps = null;
    ResultSet rs = null;

    try {

        Connection conn = daoFactory.getConnection();

        String sql =
            "SELECT " +
            "e.firstname, " +
            "e.middlename, " +
            "e.lastname, " +
            "e.badgeid, " +
            "DATE_FORMAT(e.active,'%m/%d/%Y') AS active, " +
            "d.description AS department, " +
            "et.description AS employeetype, " +
            "s.description AS shift " +
            "FROM employee e " +
            "JOIN department d ON e.departmentid = d.id " +
            "JOIN employeetype et ON e.employeetypeid = et.id " +
            "JOIN shift s ON e.shiftid = s.id " +
            "WHERE e.departmentid = ? " +
            "ORDER BY e.firstname, e.lastname, e.middlename";

        ps = conn.prepareStatement(sql);

        ps.setInt(1, departmentid);

        rs = ps.executeQuery();

        while (rs.next()) {

            JsonObject row = new JsonObject();

            row.put("firstname", rs.getString("firstname"));
            row.put("employeetype", rs.getString("employeetype"));
            row.put("badgeid", rs.getString("badgeid"));
            row.put("shift", rs.getString("shift"));
            row.put("middlename", rs.getString("middlename"));
            row.put("active", rs.getString("active"));
            row.put("department", rs.getString("department"));
            row.put("lastname", rs.getString("lastname"));

            report.add(row);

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

    return Jsoner.serialize(report);

}

}

