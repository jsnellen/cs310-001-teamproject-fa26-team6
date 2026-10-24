package edu.jsu.mcis.cs310.tas_fa26.dao;


/**
 * <p>Handles database operations for {@link Punch} objects.</p>
 * @author: Mohammad Shazadul Hasan
 */

import edu.jsu.mcis.cs310.tas_fa26.Employee;
import edu.jsu.mcis.cs310.tas_fa26.Department;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.time.LocalDateTime;
import java.sql.*;
import java.util.ArrayList;
import java.time.LocalDate;

public class PunchDAO {

    /**
     * <p>The SQL query used to find a punch by ID.</p>
     */
    private static final String QUERY_FIND = "SELECT event.id, event.terminalid, event.badgeid, event.timestamp, eventtype.description " + "FROM event JOIN eventtype ON event.eventtypeid = eventtype.id WHERE event.id = ?";
    
    /**
     * <p>The SQL query used to insert a new punch.</p>
     */
    private static final String QUERY_CREATE = "INSERT INTO event (terminalid, badgeid, timestamp, eventtypeid) VALUES (?, ?, ?, ?)";
    
    /**
     * <p>The SQL query used to find an event type ID by its description.</p>
     */
    private static final String QUERY_FIND_EVENT_TYPE = "SELECT id FROM eventtype WHERE description = ?";

    /**
     * <p>The factory used to get database connections and other DAOs.</p>
     */
    private final DAOFactory daoFactory;

    /**
     * <p>Creates a PunchDAO.</p>
     * @param daoFactory the factory used to get database connections
     */
    PunchDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * <p>Finds a punch by its ID.</p>
     * @param id the punch ID
     * @return the matching punch, or null if none is found
     * @throws DAOException if a database error occurs
     */
    public Punch find(int id) {

        Punch punch = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            Connection conn = daoFactory.getConnection();
            ps = conn.prepareStatement(QUERY_FIND);
            ps.setInt(1, id);

            rs = ps.executeQuery();

            if (rs.next()) {

                int terminalid = rs.getInt("terminalid");
                String badgeid = rs.getString("badgeid");

                Badge badge = daoFactory.getBadgeDAO().find(badgeid);

                LocalDateTime originaltimestamp =
                        rs.getTimestamp("timestamp").toLocalDateTime();

                String eventdescription = rs.getString("description");

                EventType punchtype;

                if (eventdescription.equals("Clock-In Punch")) {
                    punchtype = EventType.CLOCK_IN;
                } else if (eventdescription.equals("Clock-Out Punch")) {
                    punchtype = EventType.CLOCK_OUT;
                } else {
                    punchtype = EventType.TIME_OUT;
                }

                punch = new Punch(id, terminalid, badge, originaltimestamp, punchtype);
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

        return punch;
    }

    /**
     * <p>Saves a new punch to the database. The punch is only saved if its
     * terminal ID is 0 or matches the terminal of the employee's
     * department.</p>
     * @param punch the punch to save
     * @return the ID of the new punch, or 0 if it was not saved
     * @throws DAOException if a database error occurs
     */
    public int create(Punch punch) {

        PreparedStatement ps = null;
        ResultSet rs = null;
        int id = 0;

        try {
            Connection conn = daoFactory.getConnection();
            
            int terminalId = punch.getTerminalid();
            Badge badge = punch.getBadge();

            EmployeeDAO edao = daoFactory.getEmployeeDAO();
            DepartmentDAO ddao = daoFactory.getDepartmentDAO();

            Employee emp = edao.find(badge);   // FIXED: EmployeeDAO.find(Badge)
            Department dept = (emp.getDepartment());

            boolean authorized = (terminalId == 0) || (terminalId == dept.getTerminalId());

            if (!authorized) {
                return 0;   // unauthorized → do NOT insert
            }


            ps = conn.prepareStatement(
                    QUERY_CREATE,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setInt(1, punch.getTerminalid());
            ps.setString(2, punch.getBadge().getId());
            ps.setTimestamp(3, Timestamp.valueOf(punch.getOriginaltimestamp()));

            PreparedStatement eventTypePS = null;
            ResultSet eventTypeRS = null;

            try {
                eventTypePS = conn.prepareStatement(QUERY_FIND_EVENT_TYPE);

                String description;

                if (punch.getPunchtype() == EventType.CLOCK_IN) {
                    description = "Clock-In Punch";
                } else if (punch.getPunchtype() == EventType.CLOCK_OUT) {
                    description = "Clock-Out Punch";
                } else {
                    description = "Clock Time Out";
                }

                eventTypePS.setString(1, description);
                eventTypeRS = eventTypePS.executeQuery();

                if (eventTypeRS.next()) {
                    ps.setInt(4, eventTypeRS.getInt("id"));
                }

                ps.executeUpdate();

            } finally {

                if (eventTypeRS != null) {
                    eventTypeRS.close();
                }

                if (eventTypePS != null) {
                    eventTypePS.close();
                }
            }

            rs = ps.getGeneratedKeys();

            if (rs.next()) {
                id = rs.getInt(1);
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

        return id;
    }

    /**
     * <p>Lists a badge's punches for one date, in time order. If the next
     * day's first punch is a clock-out or time-out, it is included too.</p>
     * @param badge the badge to list punches for
     * @param date the date to list
     * @return the list of punches
     * @throws DAOException if a database error occurs
     */
    public ArrayList<Punch> list(Badge badge, LocalDate date) {

    ArrayList<Punch> punches = new ArrayList<>();

    PreparedStatement ps = null;
    ResultSet rs = null;

    try {
        Connection conn = daoFactory.getConnection();

        String sql = "SELECT event.id, event.terminalid, event.badgeid, event.timestamp, eventtype.description "
                   + "FROM event JOIN eventtype ON event.eventtypeid = eventtype.id "
                   + "WHERE event.badgeid = ? AND DATE(event.timestamp) = ? "
                   + "ORDER BY event.timestamp ASC";

        ps = conn.prepareStatement(sql);
        ps.setString(1, badge.getId());
        ps.setDate(2, java.sql.Date.valueOf(date));

        rs = ps.executeQuery();

        while (rs.next()) {

            int id = rs.getInt("id");
            int terminalid = rs.getInt("terminalid");
            String badgeid = rs.getString("badgeid");

            Badge b = daoFactory.getBadgeDAO().find(badgeid);

            LocalDateTime ts = rs.getTimestamp("timestamp").toLocalDateTime();
            String desc = rs.getString("description");

            EventType type;

            if (desc.equals("Clock-In Punch")) {
                type = EventType.CLOCK_IN;
            }
            else if (desc.equals("Clock-Out Punch")) {
                type = EventType.CLOCK_OUT;
            }
            else {
                type = EventType.TIME_OUT;
            }

            punches.add(new Punch(id, terminalid, b, ts, type));
        }

        String nextDaySql = "SELECT event.id, event.terminalid, event.badgeid, event.timestamp, eventtype.description "
                          + "FROM event JOIN eventtype ON event.eventtypeid = eventtype.id "
                          + "WHERE event.badgeid = ? AND DATE(event.timestamp) = ? "
                          + "ORDER BY event.timestamp ASC LIMIT 1";

        LocalDate nextDay = date.plusDays(1);

        PreparedStatement ps2 = conn.prepareStatement(nextDaySql);
        ps2.setString(1, badge.getId());
        ps2.setDate(2, java.sql.Date.valueOf(nextDay));

        ResultSet rs2 = ps2.executeQuery();

        if (rs2.next()) {

            String desc = rs2.getString("description");

            if (desc.equals("Clock-Out Punch") || desc.equals("Time Out Punch")) {

                int id = rs2.getInt("id");
                int terminalid = rs2.getInt("terminalid");
                String badgeid = rs2.getString("badgeid");

                Badge b = daoFactory.getBadgeDAO().find(badgeid);

                LocalDateTime ts = rs2.getTimestamp("timestamp").toLocalDateTime();

                EventType type = desc.equals("Clock-Out Punch")
                                 ? EventType.CLOCK_OUT
                                 : EventType.TIME_OUT;

                punches.add(new Punch(id, terminalid, b, ts, type));
            }
        }

    }
    catch (SQLException e) {
        throw new DAOException(e.getMessage());
    }
    finally {
        try { if (rs != null) rs.close(); } catch (Exception e) {}
        try { if (ps != null) ps.close(); } catch (Exception e) {}
    }

    return punches;
    }
    
    /**
     * <p>Lists a badge's punches between two dates, in time order.</p>
     * @param badge the badge to list punches for
     * @param begin the first date to include
     * @param end the last date to include
     * @return the list of punches
     * @throws DAOException if a database error occurs
     */
    public ArrayList<Punch> list(Badge badge, LocalDate begin, LocalDate end) {

    ArrayList<Punch> punches = new ArrayList<>();

    String sql = "SELECT event.id, event.terminalid, event.badgeid, "
            + "event.timestamp, eventtype.description "
            + "FROM event JOIN eventtype "
            + "ON event.eventtypeid = eventtype.id "
            + "WHERE event.badgeid = ? "
            + "AND DATE(event.timestamp) >= ? "
            + "AND DATE(event.timestamp) <= ? "
            + "ORDER BY event.timestamp ASC";

    try (Connection conn = daoFactory.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, badge.getId());
        ps.setDate(2, java.sql.Date.valueOf(begin));
        ps.setDate(3, java.sql.Date.valueOf(end));

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {

                int id = rs.getInt("id");
                int terminalid = rs.getInt("terminalid");
                String badgeid = rs.getString("badgeid");

                Badge b = daoFactory.getBadgeDAO().find(badgeid);

                LocalDateTime timestamp =
                        rs.getTimestamp("timestamp").toLocalDateTime();

                String description = rs.getString("description");

                EventType type;

                if (description.equals("Clock-In Punch")) {
                    type = EventType.CLOCK_IN;
                } else if (description.equals("Clock-Out Punch")) {
                    type = EventType.CLOCK_OUT;
                } else {
                    type = EventType.TIME_OUT;
                }

                punches.add(new Punch(
                        id, terminalid, b, timestamp, type));
            }
        }

    } catch (SQLException e) {
        throw new DAOException(e.getMessage());
    }

return punches;
}    
}