CREATE DATABASE IF NOT EXISTS college_db;

USE college_db;

CREATE TABLE IF NOT EXISTS students (
    registration_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20),
    student_name VARCHAR(100),
    course_code VARCHAR(100),
    course_name VARCHAR(100),
    semester VARCHAR(20),
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
)