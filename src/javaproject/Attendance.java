package javaproject;

public class Attendance {
    private int attendanceId;
    private String studentId;
    private int eventId;
    private boolean present;
 
    public Attendance(int attendanceId, String studentId,
            int eventId, boolean present) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.eventId = eventId;
        this.present = present;
    }
 
    public int getAttendanceId() { return attendanceId; }
    public String getStudentId() { return studentId; }
    public int getEventId() { return eventId; }
    public boolean isPresent() { return present; }
 
    public void setPresent(boolean present) {
        this.present = present;
    }
}
