
package edu.jsu.mcis.cs310.tas_fa26.dao;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Handles database reporting for the Time and Attendance System.
 *
 * @author Dhanraj Sah
 */
public class ReportDAO {

    /**
     * The factory used to get database connections.
     */
    private final DAOFactory daoFactory;

    /**
     * Creates a new ReportDAO.
     *
     * @param daoFactory the factory providing database connections
     */
    ReportDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Returns a JSON summary of active employee badges.
     *
     * @param departmentId department ID, or null for all departments
     * @return a JSON array containing badge summary records
     * @throws DAOException if a database error occurs
     */
    public String getBadgeSummary(Integer departmentId) {

        String sql =
            "SELECT b.id AS badgeid, " +
            "b.description AS name, " +
            "d.description AS department, " +
            "e.employeetypeid AS employeetypeid " +
            "FROM employee e " +
            "JOIN badge b ON e.badgeid = b.id " +
            "JOIN department d ON e.departmentid = d.id " +
            "WHERE e.inactive IS NULL ";

        if (departmentId != null) {
            sql += "AND e.departmentid = ? ";
        }

        sql += "ORDER BY b.description ASC, b.id ASC";

        JsonArray jsonArray = new JsonArray();

        try (Connection conn = daoFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (departmentId != null) {
                ps.setInt(1, departmentId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int typeId = rs.getInt("employeetypeid");
                    String employeeType;

                    if (typeId == 0) {
                        employeeType = "Temporary Employee";
                    } else if (typeId == 1) {
                        employeeType = "Full-Time Employee";
                    } else {
                        throw new DAOException(
                            "Unknown employee type: " + typeId
                        );
                    }

                    JsonObject record = new JsonObject();

                    record.put("badgeid",
                        rs.getString("badgeid"));

                    record.put("name",
                        rs.getString("name"));

                    record.put("department",
                        rs.getString("department"));

                    record.put("type", employeeType);

                    jsonArray.add(record);
                }
            }

        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }

        return Jsoner.serialize(jsonArray);
    }
}
