package org.example.Models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Student {
    private int registrationId;
    private String studentId;
    private String studentName;
    private String courseCode;
    private String courseName;
    private String semester;
    private LocalDateTime registrationDate;

    public Student(String studentId, String studentName, String courseCode, String courseName, String semester) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.semester = semester;
    }

    public Student(int registrationId, String studentId, String studentName,
                   String courseCode, String courseName, String semester, LocalDateTime registrationDate) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.semester = semester;
        this.registrationDate = registrationDate;
    }
    public int getRegistrationId() {
        return registrationId;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getSemester() {
        return semester;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate;
    }
}
