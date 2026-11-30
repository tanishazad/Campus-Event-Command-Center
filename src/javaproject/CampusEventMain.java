
package javaproject;

import java.sql.SQLException;
import java.util.Scanner;

public class CampusEventMain {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        EventManager manager = new EventManager();

        int choice = 0;

        do {

            System.out.println("\n===== CAMPUS EVENT COMMAND CENTER =====");
            System.out.println("1. Create Event");
            System.out.println("2. Update Event");
            System.out.println("3. Search Event Details");
            System.out.println("4. Cancel Event");
            System.out.println("5. Register Student / Allocate Seat");
            System.out.println("6. Show Event Registrations");
            System.out.println("7. Mark Attendance");
            System.out.println("8. Event Report");
            System.out.println("9. Show All Events");
            System.out.println("10. Cancel Registration / Promote Waiting Student");
            System.out.println("0. Exit");

            System.out.print("Enter choice: ");

            try {

                choice = Integer.parseInt(sc.nextLine());

                try {

                    switch (choice) {

                        case 1:

                            System.out.print("Event ID: ");
                            int id = Integer.parseInt(sc.nextLine());

                            System.out.print("Event name: ");
                            String title = sc.nextLine();

                            System.out.print("Date (YYYY-MM-DD): ");
                            String date = sc.nextLine();

                            System.out.print("Start time (HH:MM:SS): ");
                            String start = sc.nextLine();

                            System.out.print("End time (HH:MM:SS): ");
                            String end = sc.nextLine();

                            System.out.print("Venue: ");
                            String venue = sc.nextLine();

                            System.out.print("Capacity: ");
                            int capacity = Integer.parseInt(sc.nextLine());

                            Event event = new Event(
                                    id, title, date, start,
                                    end, venue, capacity);

                            manager.addEvent(event);

                            break;

                        case 2:

                            System.out.print("Event ID: ");
                            int updateId = Integer.parseInt(sc.nextLine());

                            System.out.print("New name: ");
                            String newTitle = sc.nextLine();

                            System.out.print("New date (YYYY-MM-DD): ");
                            String newDate = sc.nextLine();

                            System.out.print("New start time (HH:MM:SS): ");
                            String newStart = sc.nextLine();

                            System.out.print("New end time (HH:MM:SS): ");
                            String newEnd = sc.nextLine();

                            System.out.print("New venue: ");
                            String newVenue = sc.nextLine();

                            System.out.print("New capacity: ");
                            int newCapacity = Integer.parseInt(sc.nextLine());

                            manager.updateEvent(
                                    updateId, newTitle, newDate,
                                    newStart, newEnd, newVenue,
                                    newCapacity);

                            break;

                        case 3:

                            System.out.print("Enter event ID: ");
                            int searchId = Integer.parseInt(sc.nextLine());

                            manager.searchEvent(searchId);

                            break;

                        case 4:

                            System.out.print("Enter event ID: ");
                            int cancelId = Integer.parseInt(sc.nextLine());

                            manager.cancelEvent(cancelId);

                            break;

                        case 5:

                            System.out.print("Student ID: ");
                            String studentId = sc.nextLine();

                            System.out.print("Student name: ");
                            String studentName = sc.nextLine();

                            System.out.print("Email: ");
                            String email = sc.nextLine();

                            System.out.print("Event ID: ");
                            int eventId = Integer.parseInt(sc.nextLine());

                            manager.registerStudent(
                                    studentId, studentName,
                                    email, eventId);

                            break;

                        case 6:

                            System.out.print("Event ID: ");
                            int reportEvent = Integer.parseInt(sc.nextLine());

                            manager.showRegistrations(reportEvent);

                            break;

                        case 7:

                            System.out.print("Student ID: ");
                            String attendStudent = sc.nextLine();

                            System.out.print("Event ID: ");
                            int attendEvent = Integer.parseInt(sc.nextLine());

                            System.out.print("Present? (true/false): ");
                            boolean present = Boolean.parseBoolean(
                                    sc.nextLine());

                            manager.markAttendance(
                                    attendStudent, attendEvent, present);

                            break;

                        case 8:

                            System.out.print("Event ID: ");
                            int eventReportId = Integer.parseInt(sc.nextLine());

                            manager.showReport(eventReportId);

                            break;

                        case 9:

                            manager.showAllEvents();

                            break;

                        case 10:

                            System.out.print("Student ID to cancel: ");
                            String cancelStudent = sc.nextLine();

                            System.out.print("Event ID: ");
                            int cancelEventId = Integer.parseInt(sc.nextLine());

                            manager.cancelRegistration(
                                    cancelStudent, cancelEventId);

                            break;

                        case 0:

                            System.out.println(
                                    "Thank you for using Campus Event Command Center");

                            break;

                        default:

                            System.out.println(
                                    "Enter only the given options");
                    }

                } catch (SQLException e) {

                    System.out.println(
                            "Database Error: " + e.getMessage());

                } catch (NumberFormatException e) {

                    System.out.println(
                            "Please enter a valid number");
                }

            } catch (NumberFormatException e) {

                System.out.println(
                        "Invalid menu choice. Enter a number.");

                choice = -1;
            }

        } while (choice != 0);

        sc.close();
    }
}
