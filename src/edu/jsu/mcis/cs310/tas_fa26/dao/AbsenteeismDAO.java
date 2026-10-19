package edu.jsu.mcis.cs310.tas_fa26.dao;

import edu.jsu.mcis.cs310.tas_fa26.Absenteeism;
import edu.jsu.mcis.cs310.tas_fa26.Employee;
import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class AbsenteeismDAO {

    private static final String QUERY_CREATE ="INSERT INTO absenteeism (employeeid, payperiod, percentage) "+ "VALUES (?, ?, ?) "+ "ON DUPLICATE KEY UPDATE percentage = VALUES(percentage)";

    private static final String QUERY_FIND = "SELECT percentage FROM absenteeism "+ "WHERE employeeid = ? AND payperiod = ?";

    private final DAOFactory daoFactory;

    AbsenteeismDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public void create(Absenteeism absenteeism) {

        String sql = QUERY_CREATE;
        PreparedStatement ps = null;

        try {
            Connection conn = daoFactory.getConnection();
            
                ps = conn.prepareStatement(sql);
                ps.setInt(
                        1,
                        absenteeism.getEmployee().getId());
                ps.setDate(
                        2,
                        Date.valueOf(absenteeism.getPayperiod()));
                ps.setBigDecimal(
                        3,
                        absenteeism.getPercentage());

                int rows = ps.executeUpdate();
            
        }
        catch (SQLException e) {
            throw new DAOException(e.getMessage());
        }
        finally {
            if (ps != null) {
                try {
                    ps.close();
                }
                catch (SQLException e) {
                    throw new DAOException(e.getMessage());
                }
            }
        }
    }

    public Absenteeism find(Employee employee, LocalDate payperiod) {

        Absenteeism absenteeism = null;

        LocalDate sunday = payperiod.with(
                TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));

        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Connection conn = daoFactory.getConnection();


                ps = conn.prepareStatement(QUERY_FIND);
                ps.setInt(1, employee.getId());
                ps.setDate(2, Date.valueOf(sunday));

                rs = ps.executeQuery();

                if (rs.next()) {
                    absenteeism = new Absenteeism(
                            employee,
                            sunday,
                            rs.getBigDecimal("percentage"));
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

        return absenteeism;
    }
}