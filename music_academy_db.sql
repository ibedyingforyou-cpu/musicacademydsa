-- Music Academy Management System Database
-- MySQL Database Schema

CREATE DATABASE IF NOT EXISTS music_academy;
USE music_academy;

-- Users Table (Students and Admins)
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    address VARCHAR(255),
    city VARCHAR(50),
    role ENUM('student', 'admin') DEFAULT 'student',
    profile_image LONGBLOB,
    date_joined TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Courses Table
CREATE TABLE courses (
    course_id INT PRIMARY KEY AUTO_INCREMENT,
    course_name VARCHAR(100) NOT NULL,
    course_code VARCHAR(20) UNIQUE NOT NULL,
    description TEXT,
    instructor_name VARCHAR(100) NOT NULL,
    duration_weeks INT,
    level ENUM('beginner', 'intermediate', 'advanced') DEFAULT 'beginner',
    capacity INT,
    course_fee DECIMAL(10, 2),
    start_date DATE,
    end_date DATE,
    image LONGBLOB,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Enrollments Table
CREATE TABLE enrollments (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('active', 'completed', 'dropped') DEFAULT 'active',
    attendance_count INT DEFAULT 0,
    performance_score DECIMAL(5, 2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id),
    UNIQUE KEY unique_enrollment (user_id, course_id)
);

-- Classes/Sessions Table
CREATE TABLE classes (
    class_id INT PRIMARY KEY AUTO_INCREMENT,
    course_id INT NOT NULL,
    class_date DATE NOT NULL,
    class_time TIME NOT NULL,
    venue VARCHAR(255),
    instructor VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- Attendance Table
CREATE TABLE attendance (
    attendance_id INT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id INT NOT NULL,
    class_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    is_present BOOLEAN DEFAULT FALSE,
    remarks VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id),
    FOREIGN KEY (class_id) REFERENCES classes(class_id)
);

-- Fees/Payments Table
CREATE TABLE fees (
    fee_id INT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id INT NOT NULL,
    course_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    due_date DATE,
    payment_date DATE,
    payment_method ENUM('cash', 'card', 'bank_transfer', 'cheque') DEFAULT 'cash',
    status ENUM('pending', 'paid', 'overdue') DEFAULT 'pending',
    transaction_id VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- Performance Evaluations Table
CREATE TABLE evaluations (
    evaluation_id INT PRIMARY KEY AUTO_INCREMENT,
    enrollment_id INT NOT NULL,
    course_id INT NOT NULL,
    evaluator VARCHAR(100),
    skills_rating DECIMAL(3, 1),
    theory_rating DECIMAL(3, 1),
    practice_rating DECIMAL(3, 1),
    overall_rating DECIMAL(3, 1),
    feedback TEXT,
    evaluation_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (enrollment_id) REFERENCES enrollments(enrollment_id),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

-- Create Indexes for better performance
CREATE INDEX idx_user_role ON users(role);
CREATE INDEX idx_enrollment_user ON enrollments(user_id);
CREATE INDEX idx_enrollment_course ON enrollments(course_id);
CREATE INDEX idx_attendance_enrollment ON attendance(enrollment_id);
CREATE INDEX idx_fees_enrollment ON fees(enrollment_id);
CREATE INDEX idx_classes_course ON classes(course_id);

-- Insert Sample Admin User (password: admin123)
INSERT INTO users (username, email, password, first_name, last_name, role, is_active) 
VALUES ('admin', 'admin@musicacademy.com', 'JAvlGPq9JyTdtvBO6x2llnRI1+gxwIyPqCKAn3THIKk=', 'Admin', 'User', 'admin', TRUE);

-- Insert Sample Courses
INSERT INTO courses (course_name, course_code, description, instructor_name, duration_weeks, level, capacity, course_fee, start_date) VALUES
('Piano Basics', 'PB101', 'Learn fundamentals of piano playing', 'Rajesh Kumar', 12, 'beginner', 20, 5000.00, '2026-06-01'),
('Guitar Essentials', 'GE102', 'Master guitar techniques from scratch', 'Priya Singh', 12, 'beginner', 25, 4500.00, '2026-06-01'),
('Vocal Training', 'VT103', 'Develop your singing voice', 'Anita Sharma', 16, 'intermediate', 15, 6000.00, '2026-06-15'),
('Advanced Piano', 'AP201', 'Classical and contemporary piano', 'Rajesh Kumar', 20, 'advanced', 10, 8000.00, '2026-07-01'),
('Music Theory', 'MT104', 'Complete guide to music theory', 'Dr. Vikram Patel', 10, 'intermediate', 30, 3500.00, '2026-06-10');

