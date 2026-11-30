package javaproject;

public class Registration {
    private int registrationId;
    private String studentId;
    private int eventId;
    private String status;

    public Registration(int registrationId, String studentId,
            int eventId, String status) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.eventId = eventId;
        this.status = status;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public String getStudentId() {
        return studentId;
    }

    public int getEventId() {
        return eventId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

 