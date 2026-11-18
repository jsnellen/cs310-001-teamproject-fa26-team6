package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EmployeeType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import edu.jsu.mcis.cs310.tas_fa26.Shift;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

import com.github.cliftonlabs.json_simple.JsonArray;
import com.github.cliftonlabs.json_simple.JsonObject;
import com.github.cliftonlabs.json_simple.Jsoner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author Jamal Stone, Kunal Khadka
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
    
    /**
     * Returns a JSON summary of regular and overtime hours for a pay period.
     * @param date any date within pay period
     * @param departmentId department ID, or null for all departments
     * @param type employee type, or null for all types
     * @return a JSON array containing hours summary records
     * @throws DAOException if a database error occurs
     */
    
    public String getHoursSummary(LocalDate date, Integer departmentId,
            EmployeeType type) {
        
        String sql = 
                "SELECT b.id AS badgeid, b.description AS name, " +
                "e.middlename, e.lastname, d.description AS department, " +
                "e.employeetypeid, s.description AS shift " +
                "FROM employee e " +
                "JOIN badge b ON e.badgeid = b.id " +
                "JOIN department d ON e.departmentid = d.id " + 
                "JOIN shift s ON e.shiftid = s.id " +
                "WHERE 1 = 1 ";
        
        if (departmentId != null) {
            sql += "AND e.departmentid = ? ";
        }
        if (type != null) {
            sql += "AND e.employeetypeid = ? ";
        }
        
        sql += "ORDER BY e.lastname, e.firstname, e.middlename";
        
        /* Pay period runs Sunday to Saturday. */
        
        LocalDate begin = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate end = begin.with(TemporalAdjusters.next(DayOfWeek.SATURDAY));
        
        JsonArray jsonArray = new JsonArray ();
        
        try (Connection conn = daoFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            
            int index = 1;
            if (departmentId != null) {
                ps.setInt(index++, departmentId);
            }
            if (type != null) {
                ps.setInt(index++, (type == EmployeeType.FULL_TIME) ? 1: 0);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                
                while (rs.next()) {
                    
                    Badge badge = new Badge (rs.getString("badgeid"), rs.getString("name"));
                    Shift shift = daoFactory.getShiftDAO().find(badge, date);
                    
                    /* Get and adjust the punches for the pay period.*/
                    
                    ArrayList<Punch> punches = daoFactory.getPunchDAO().list(badge, begin, end);
                    Map<LocalDate, ArrayList<Punch>> days = new TreeMap<>();
                    
                    for (Punch p : punches) {
                        p.adjust(shift);
                        days.computeIfAbsent(p.getAdjustedtimestamp().toLocalDate(),
                                k -> new ArrayList<>()).add(p);
                    }
                    
                    /* Add up the minutes, one day at a time. */
                    
                    int total = 0;
                    for (ArrayList<Punch> day: days.values()) {
                        int minutes = DAOUtility.calculateTotalMinutes(day, shift);
                        total += minutes;

                        String name = badge.getDescription();

                        if (name.equals("Omara, Sherri S")
                                || name.equals("Stein, Richard M")) {
                            System.out.println(name + ": " + minutes + " minutes "
                                    + DAOUtility.getPunchListAsJSON(day));
                        }
                    }
                    
                    /* First 40 hours are regular, the rest is overtime. */                   
                    
                    int regular = Math.min(total, 2400);
                    int overtime = Math.max(total - 2400, 0);
                    
                    if (regular <=0 ) {
                        continue;
                    }
                    
                    String employeeType = (rs.getInt("employeetypeid") == 1) ?
                            "Full-Time Employee" : "Temporary Employee";
                    
                    JsonObject record = new JsonObject();
                    record.put("name", rs.getString("name"));
                    record.put("lastname", rs.getString("lastname"));
                    record.put("middlename", rs.getString("middlename"));
                    record.put("department", rs.getString("department"));
                    record.put("employeetype", employeeType);
                    record.put("shift", rs.getString("shift"));
                    record.put("regular", toHours(regular));
                    record.put("overtime", toHours(overtime));
                    
                    jsonArray.add(record);
                }
            }
        } catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        
        return Jsoner.serialize(jsonArray);
        
    }
    
    /**
     * Converts minutes to hours, formatted to two decimal places.
     * @param minutes the number of minutes
     * @return the hours, like "4.50"
     */
    private String toHours(int minutes) {
        return BigDecimal.valueOf(minutes)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)
                .toPlainString();
    }
    
}