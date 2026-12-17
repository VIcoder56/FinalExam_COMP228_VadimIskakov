package org.example.Repositories;

import org.example.DatabaseConnection;
import org.example.Models.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";

        try (
                Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while(resultSet.next()) {
                students.add(fillingStudent(resultSet));
            }
        }

        return students;
    }

    public int addStudent(Student student) throws SQLException {
        String sql = """
                INSERT INTO students
                (student_id, student_name, course_code, course_name, semester)
                VALUES(?, ?, ?, ?, ?)
                """;

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getStudentName());
            statement.setString(3, student.getCourseCode());
            statement.setString(4, student.getCourseName());
            statement.setString(5, student.getSemester());
            return statement.executeUpdate();
        }
    }

    public int updateStudent(Student student) throws SQLException {
        String sql = """
                UPDATE students
                SET student_id = ?, student_name = ?, course_code = ?,
                    course_name = ?, semester = ?
                WHERE registration_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setString(1, student.getStudentId());
            statement.setString(2, student.getStudentName());
            statement.setString(3, student.getCourseCode());
            statement.setString(4, student.getCourseName());
            statement.setString(5, student.getSemester());
            statement.setInt(6, student.getRegistrationId());
            return statement.executeUpdate();
        }
    }

    public int deleteStudent(int registrationId) throws SQLException {
        String sql = """
                DELETE FROM students
                WHERE registration_id = ?
                """;

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setInt(1, registrationId);
            return statement.executeUpdate();
        }
    }

    public List<Student> searchStudents(String keyword) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = """
                SELECT * FROM students
                WHERE student_name LIKE ? OR student_id LIKE ?
                """;
        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setString(1, "%" + keyword + "%");
            statement.setString(2, "%" + keyword + "%");
            try(ResultSet result = statement.executeQuery()) {
                while(result.next()) {
                    students.add(fillingStudent(result));
                }
                return students;
            }
        }
    }

    private Student fillingStudent(ResultSet resultSet) throws SQLException {
        int registrationId = resultSet.getInt("registration_id");
        String studentId = resultSet.getString("student_id");
        String studentName = resultSet.getString("student_name");
        String courseCode = resultSet.getString("course_code");
        String courseName = resultSet.getString("course_name");
        String semester = resultSet.getString("semester");
        LocalDateTime registrationDate =
                resultSet.getObject("registration_date", LocalDateTime.class);

        return new Student(
                registrationId, studentId, studentName,
                courseCode, courseName, semester, registrationDate
        );
    }
}
