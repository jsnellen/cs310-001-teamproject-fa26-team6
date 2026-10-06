package edu.jsu.mcis.cs310.tas_fa26.dao;

/*
Author: Mohammad Shazadul Hasan

*/
import edu.jsu.mcis.cs310.tas_fa26.Badge;
import edu.jsu.mcis.cs310.tas_fa26.EventType;
import edu.jsu.mcis.cs310.tas_fa26.Punch;
import java.time.LocalDateTime;
import java.sql.*;

public class PunchDAO {

    private static final String QUERY_FIND = "SELECT event.id, event.terminalid, event.badgeid, event.timestamp, eventtype.description " + "FROM event JOIN eventtype ON event.eventtypeid = eventtype.id WHERE event.id = ?";
    private static final String QUERY_CREATE = "INSERT INTO event (terminalid, badgeid, timestamp, eventtypeid) VALUES (?, ?, ?, ?)";
    private static final String QUERY_FIND_EVENT_TYPE = "SELECT id FROM eventtype WHERE description = ?";

    private final DAOFactory daoFactory;

    PunchDAO(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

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

    public int create(Punch punch) {

        PreparedStatement ps = null;
        ResultSet rs = null;
        int id = 0;

        try {
            Connection conn = daoFactory.getConnection();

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
}