CREATE DATABASE campus_event;

USE campus_event;

CREATE TABLE events (
    event_id INT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    event_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    venue VARCHAR(100) NOT NULL,
    capacity INT NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    CHECK (capacity > 0)
);

CREATE TABLE students (
    student_id VARCHAR(20) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(100)
);

CREATE TABLE registrations (
    registration_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    event_id INT NOT NULL,
    registration_status VARCHAR(20) NOT NULL,
    UNIQUE (student_id, event_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (event_id) REFERENCES events(event_id)
);

CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    event_id INT NOT NULL,
    present BOOLEAN DEFAULT FALSE,
    UNIQUE (student_id, event_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (event_id) REFERENCES events(event_id)
);

INSERT INTO events
(event_id, title, event_date, start_time, end_time, venue, capacity, status)
VALUES
(101, 'Tech Fest', '2026-12-10', '10:00:00', '15:00:00',
 'Main Auditorium', 2, 'ACTIVE');

INSERT INTO students
(student_id, student_name, email)
VALUES
('STU101', 'Aman', 'aman@example.com'),
('STU102', 'Riya', 'riya@example.com'),
('STU103', 'Rahul', 'rahul@example.com'),
('STU104', 'Priya', 'priya@example.com');

SHOW TABLES;

SELECT * FROM events;

SELECT * FROM students;

SELECT * FROM registrations;

SELECT * FROM attendance;

 

