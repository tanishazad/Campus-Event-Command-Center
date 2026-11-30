package javaproject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;	
import java.util.Queue;

public class EventManager {
    HashMap<Integer, Event> events = new HashMap<>();
    HashMap<String, Student> students = new HashMap<>();
    HashMap<Integer, Queue<String>> waitingLists = new HashMap<>();
    ArrayList<Registration> registrations = new ArrayList<>();

    public void addEvent(Event event) throws SQLException {
        validateEvent(event);
        checkConflict(event);
        String sql = "INSERT INTO events "
                + "(event_id, title, event_date, start_time, "
                + "end_time, venue, capacity, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, event.getEventId());
            ps.setString(2, event.getTitle());
            ps.setString(3, event.getEventDate());
            ps.setString(4, event.getStartTime());
            ps.setString(5, event.getEndTime());
            ps.setString(6, event.getVenue());
            ps.setInt(7, event.getCapacity());
            ps.executeUpdate();
            events.put(event.getEventId(), event);
            System.out.println("Event created successfully");
        }
    }

    public void addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students "
                + "(student_id, student_name, email) VALUES (?, ?, ?)";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getEmail());
            ps.executeUpdate();
            students.put(student.getStudentId(), student);
            System.out.println("Student added successfully");
        }
    }

    private void validateEvent(Event event) throws SQLException {
        if (event.getCapacity() <= 0) {
            throw new SQLException("Capacity must be greater than zero.");
        }
        try {
            LocalTime start = LocalTime.parse(event.getStartTime());
            LocalTime end = LocalTime.parse(event.getEndTime());
            if (!end.isAfter(start)) {
                throw new SQLException(
                        "End time must be later than start time.");
            }
        } catch (java.time.format.DateTimeParseException e) {
            throw new SQLException(
                    "Enter time in HH:MM:SS format.");
        }
    }

    public void updateEvent(int id, String title, String date,
            String start, String end, String venue, int capacity)
            throws SQLException {
        if (capacity <= 0) {
            throw new SQLException("Capacity must be greater than zero.");
        }
        LocalTime newStart;
        LocalTime newEnd;
        try {
            newStart = LocalTime.parse(start);
            newEnd = LocalTime.parse(end);
            if (!newEnd.isAfter(newStart)) {
                throw new SQLException(
                        "End time must be later than start time.");
            }
        } catch (java.time.format.DateTimeParseException e) {
            throw new SQLException("Enter time in HH:MM:SS format.");
        }
        Event updatedEvent = new Event(
                id, title, date, start, end, venue, capacity);
        checkConflict(updatedEvent, id);
        String sql = "UPDATE events SET title=?, event_date=?, "
                + "start_time=?, end_time=?, venue=?, capacity=? "
                + "WHERE event_id=? AND status='ACTIVE'";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, date);
            ps.setString(3, start);
            ps.setString(4, end);
            ps.setString(5, venue);
            ps.setInt(6, capacity);
            ps.setInt(7, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                events.put(id, updatedEvent);
                System.out.println("Event updated successfully");
            } else {
                System.out.println("Event not found or already cancelled");
            }
        }
    }

    public void searchEvent(int id) throws SQLException {
        String sql = "SELECT * FROM events WHERE event_id=?";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int capacity = rs.getInt("capacity");
                    System.out.println("\n------ EVENT DETAILS ------");
                    System.out.println("Event ID   : " + rs.getInt("event_id"));
                    System.out.println("Name       : " + rs.getString("title"));
                    System.out.println("Date       : " + rs.getDate("event_date"));
                    System.out.println("Start Time : " + rs.getTime("start_time"));
                    System.out.println("End Time   : " + rs.getTime("end_time"));
                    System.out.println("Venue      : " + rs.getString("venue"));
                    System.out.println("Capacity   : " + capacity);
                    System.out.println("Status     : " + rs.getString("status"));
                    String countSql = "SELECT COUNT(*) AS total "
                            + "FROM registrations WHERE event_id=? "
                            + "AND registration_status='CONFIRMED'";
                    try (PreparedStatement countPs =
                            con.prepareStatement(countSql)) {
                        countPs.setInt(1, id);
                        try (ResultSet countRs = countPs.executeQuery()) {
                            countRs.next();
                            int booked = countRs.getInt("total");
                            System.out.println("Seats Booked: " + booked);
                            System.out.println("Seats Left  : "
                                    + Math.max(0, capacity - booked));
                        }
                    }
                    System.out.println("---------------------------");
                } else {
                    System.out.println("Event not found");
                }
            }
        }
    }

    public void showAllEvents() throws SQLException {
        String sql = "SELECT * FROM events";
        try (Connection con = new Util().sqlConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println("\nEvent ID   : " + rs.getInt("event_id"));
                System.out.println("Name       : " + rs.getString("title"));
                System.out.println("Date       : " + rs.getDate("event_date"));
                System.out.println("Start Time : " + rs.getTime("start_time"));
                System.out.println("End Time   : " + rs.getTime("end_time"));
                System.out.println("Venue      : " + rs.getString("venue"));
                System.out.println("Capacity   : " + rs.getInt("capacity"));
                System.out.println("Status     : " + rs.getString("status"));
            }
        }
    }

    public void cancelEvent(int id) throws SQLException {
        String sql = "UPDATE events SET status='CANCELLED' "
                + "WHERE event_id=?";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Event cancelled successfully");
            } else {
                System.out.println("Event not found");
            }
        }
    }

    public void registerStudent(String studentId, int eventId)
            throws SQLException {
        registerStudent(studentId, null, null, eventId);
    }

    public void registerStudent(String studentId, String studentName,
            String email, int eventId) throws SQLException {
        String eventSql = "SELECT capacity, status FROM events "
                + "WHERE event_id=? FOR UPDATE";
        try (Connection con = new Util().sqlConnection()) {
            con.setAutoCommit(false);
            try {
                int capacity;
                String eventStatus;
                try (PreparedStatement ps =
                        con.prepareStatement(eventSql)) {
                    ps.setInt(1, eventId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Event not found");
                            con.rollback();
                            return;
                        }
                        capacity = rs.getInt("capacity");
                        eventStatus = rs.getString("status");
                    }
                }
                if (!eventStatus.equalsIgnoreCase("ACTIVE")) {
                    System.out.println(
                            "Cannot register. Event is not active.");
                    con.rollback();
                    return;
                }
                String duplicateSql = "SELECT registration_id "
                        + "FROM registrations "
                        + "WHERE student_id=? AND event_id=?";
                try (PreparedStatement ps =
                        con.prepareStatement(duplicateSql)) {
                    ps.setString(1, studentId);
                    ps.setInt(2, eventId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            System.out.println(
                                    "Duplicate registration not allowed");
                            con.rollback();
                            return;
                        }
                    }
                }
                boolean studentExists = false;
                String studentSql = "SELECT student_id FROM students "
                        + "WHERE student_id=?";
                try (PreparedStatement ps =
                        con.prepareStatement(studentSql)) {
                    ps.setString(1, studentId);
                    try (ResultSet rs = ps.executeQuery()) {
                        studentExists = rs.next();
                    }
                }
                if (!studentExists) {
                    if (studentName == null || email == null) {
                        System.out.println(
                                "Enter student name and email.");
                        con.rollback();
                        return;
                    }
                    String insertStudentSql = "INSERT INTO students "
                            + "(student_id, student_name, email) "
                            + "VALUES (?, ?, ?)";
                    try (PreparedStatement ps =
                            con.prepareStatement(insertStudentSql)) {
                        ps.setString(1, studentId);
                        ps.setString(2, studentName);
                        ps.setString(3, email);
                        ps.executeUpdate();
                    }
                    System.out.println("Student added successfully");
                } else {
                    System.out.println(
                            "Student already exists. Using existing details.");
                }
                int confirmed = 0;
                String countSql = "SELECT COUNT(*) AS total "
                        + "FROM registrations WHERE event_id=? "
                        + "AND registration_status='CONFIRMED'";
                try (PreparedStatement ps =
                        con.prepareStatement(countSql)) {
                    ps.setInt(1, eventId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        confirmed = rs.getInt("total");
                    }
                }
                String registrationStatus;
                if (confirmed < capacity) {
                    registrationStatus = "CONFIRMED";
                } else {
                    registrationStatus = "WAITLIST";
                }
                String insertRegistrationSql =
                        "INSERT INTO registrations "
                        + "(student_id, event_id, registration_status) "
                        + "VALUES (?, ?, ?)";
                try (PreparedStatement ps =
                        con.prepareStatement(insertRegistrationSql)) {
                    ps.setString(1, studentId);
                    ps.setInt(2, eventId);
                    ps.setString(3, registrationStatus);
                    ps.executeUpdate();
                }
                con.commit();
                registrations.add(new Registration(
                        registrations.size() + 1,
                        studentId,
                        eventId,
                        registrationStatus));
                if (registrationStatus.equals("CONFIRMED")) {
                    System.out.println("Seat allocated successfully");
                } else {
                    Queue<String> queue = waitingLists.get(eventId);
                    if (queue == null) {
                        queue = new LinkedList<>();
                        waitingLists.put(eventId, queue);
                    }
                    queue.offer(studentId);
                    System.out.println(
                            "Event is full. Student added to waiting list.");
                }
                System.out.println("Registration saved successfully");
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void showRegistrations(int eventId) throws SQLException {
        ArrayList<Registration> list = new ArrayList<>();
        try (Connection con = new Util().sqlConnection()) {
            // Check whether the event exists first
            String eventSql = "SELECT event_id FROM events WHERE event_id=?";
            try (PreparedStatement eventPs = con.prepareStatement(eventSql)) {
                eventPs.setInt(1, eventId);
                try (ResultSet eventRs = eventPs.executeQuery()) {
                    if (!eventRs.next()) {
                        System.out.println("Event not found");
                        return;
                    }
                }
            }
            // Fetch registrations for the existing event
            String sql = "SELECT * FROM registrations WHERE event_id=? "
                    + "ORDER BY registration_id";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new Registration(
                                rs.getInt("registration_id"),
                                rs.getString("student_id"),
                                rs.getInt("event_id"),
                                rs.getString("registration_status")));
                    }
                }
            }
        }
        if (list.isEmpty()) {
            System.out.println("No registrations found");
            return;
        }
        System.out.println("\n--- REGISTRATION LIST ---");
        list.stream()
                .filter(r -> r.getEventId() == eventId)
                .forEach(r -> System.out.println(
                        r.getStudentId() + " : " + r.getStatus()));
    }

    public void cancelRegistration(String studentId, int eventId)
            throws SQLException {
        String checkSql = "SELECT registration_status FROM registrations "
                + "WHERE student_id=? AND event_id=?";
        try (Connection con = new Util().sqlConnection()) {
            con.setAutoCommit(false);
            try {
                String oldStatus;
                try (PreparedStatement ps =
                        con.prepareStatement(checkSql)) {
                    ps.setString(1, studentId);
                    ps.setInt(2, eventId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Registration not found");
                            con.rollback();
                            return;
                        }
                        oldStatus = rs.getString("registration_status");
                    }
                }
                String deleteSql = "DELETE FROM registrations "
                        + "WHERE student_id=? AND event_id=?";
                try (PreparedStatement ps =
                        con.prepareStatement(deleteSql)) {
                    ps.setString(1, studentId);
                    ps.setInt(2, eventId);
                    ps.executeUpdate();
                }
                if (oldStatus.equals("CONFIRMED")) {
                    promoteNextStudent(con, eventId);
                }
                con.commit();
                System.out.println("Registration cancelled successfully");
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private void promoteNextStudent(Connection con, int eventId)
            throws SQLException {
        String selectSql = "SELECT student_id FROM registrations "
                + "WHERE event_id=? AND registration_status='WAITLIST' "
                + "ORDER BY registration_id LIMIT 1 FOR UPDATE";
        String nextStudent = null;
        try (PreparedStatement ps = con.prepareStatement(selectSql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nextStudent = rs.getString("student_id");
                }
            }
        }
        if (nextStudent != null) {
            String updateSql = "UPDATE registrations "
                    + "SET registration_status='CONFIRMED' "
                    + "WHERE student_id=? AND event_id=?";
            try (PreparedStatement ps =
                    con.prepareStatement(updateSql)) {
                ps.setString(1, nextStudent);
                ps.setInt(2, eventId);
                ps.executeUpdate();
            }
            Queue<String> queue = waitingLists.get(eventId);
            if (queue != null) {
                queue.remove(nextStudent);
            }
            System.out.println(
                    "Waiting-list student " + nextStudent
                    + " has been allocated the available seat.");
        } else {
            System.out.println(
                    "No student is waiting for this event.");
        }
    }

    public void markAttendance(String studentId, int eventId,
            boolean present) throws SQLException {
        String checkSql = "SELECT registration_id FROM registrations "
                + "WHERE student_id=? AND event_id=? "
                + "AND registration_status='CONFIRMED'";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement checkPs =
                     con.prepareStatement(checkSql)) {
            checkPs.setString(1, studentId);
            checkPs.setInt(2, eventId);
            try (ResultSet rs = checkPs.executeQuery()) {
                if (!rs.next()) {
                    System.out.println(
                            "Attendance not allowed. Student is not confirmed.");
                    return;
                }
            }
            String attendanceCheck = "SELECT attendance_id FROM attendance "
                    + "WHERE student_id=? AND event_id=?";
            boolean exists;
            try (PreparedStatement ps =
                    con.prepareStatement(attendanceCheck)) {
                ps.setString(1, studentId);
                ps.setInt(2, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    exists = rs.next();
                }
            }
            if (exists) {
                String updateSql = "UPDATE attendance SET present=? "
                        + "WHERE student_id=? AND event_id=?";
                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {
                    ps.setBoolean(1, present);
                    ps.setString(2, studentId);
                    ps.setInt(3, eventId);
                    ps.executeUpdate();
                }
            } else {
                String insertSql = "INSERT INTO attendance "
                        + "(student_id, event_id, present) VALUES (?, ?, ?)";
                try (PreparedStatement ps =
                        con.prepareStatement(insertSql)) {
                    ps.setString(1, studentId);
                    ps.setInt(2, eventId);
                    ps.setBoolean(3, present);
                    ps.executeUpdate();
                }
            }
            System.out.println("Attendance saved");
        }
    }

    public void showReport(int eventId) throws SQLException {
        String eventSql = "SELECT capacity FROM events WHERE event_id=?";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement eventPs =
                     con.prepareStatement(eventSql)) {
            eventPs.setInt(1, eventId);
            int capacity;
            try (ResultSet rs = eventPs.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Event not found");
                    return;
                }
                capacity = rs.getInt("capacity");
            }
            int confirmed = 0;
            int waiting = 0;
            String countSql = "SELECT registration_status, COUNT(*) AS total "
                    + "FROM registrations WHERE event_id=? "
                    + "GROUP BY registration_status";
            try (PreparedStatement ps =
                    con.prepareStatement(countSql)) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String status =
                                rs.getString("registration_status");
                        if (status.equals("CONFIRMED")) {
                            confirmed = rs.getInt("total");
                        } else if (status.equals("WAITLIST")) {
                            waiting = rs.getInt("total");
                        }
                    }
                }
            }
            int present = 0;
            String attendanceSql = "SELECT COUNT(*) AS total "
                    + "FROM attendance WHERE event_id=? AND present=true";
            try (PreparedStatement ps =
                    con.prepareStatement(attendanceSql)) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    present = rs.getInt("total");
                }
            }
            double utilization = capacity == 0
                    ? 0 : confirmed * 100.0 / capacity;
            System.out.println("\n--- EVENT REPORT ---");
            System.out.println("Confirmed Seats : " + confirmed);
            System.out.println("Waiting List    : " + waiting);
            System.out.println("Students Present: " + present);
            System.out.println("Seat Utilization: " + utilization + "%");
        }
    }

    public void checkConflict(Event event) throws SQLException {
        checkConflict(event, -1);
    }

    private void checkConflict(Event event, int excludeEventId)
            throws SQLException {
        String sql = "SELECT event_id, start_time, end_time FROM events "
                + "WHERE event_date=? AND status='ACTIVE'";
        try (Connection con = new Util().sqlConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, event.getEventDate());
            try (ResultSet rs = ps.executeQuery()) {
                LocalTime newStart = LocalTime.parse(event.getStartTime());
                LocalTime newEnd = LocalTime.parse(event.getEndTime());
                while (rs.next()) {
                    int existingId = rs.getInt("event_id");
                    if (existingId == excludeEventId) {
                        continue;
                    }
                    LocalTime oldStart =
                            rs.getTime("start_time").toLocalTime();
                    LocalTime oldEnd =
                            rs.getTime("end_time").toLocalTime();
                    if (newStart.isBefore(oldEnd)
                            && newEnd.isAfter(oldStart)) {
                        throw new SQLException(
                                "Schedule conflict: Another event "
                                + "is already scheduled during this time.");
                    }
                }
            }
        }
    }
}
