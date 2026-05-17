package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/user/enrollment")
public class EnrollmentServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"student".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = Integer.parseInt(String.valueOf(session.getAttribute("userId")));
        int courseId = Integer.parseInt(request.getParameter("courseId"));
        String action = request.getParameter("action");

        if ("drop".equals(action)) {
            updateEnrollment(userId, courseId, "dropped");
            session.setAttribute("success", "Course dropped. Your previous fee records remain available in My Fees.");
        } else {
            if (enroll(userId, courseId)) {
                session.setAttribute("success", "Enrollment complete. Course, classes, and fee details are now shown below.");
            } else {
                session.setAttribute("error", "Enrollment could not be completed.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/user/dashboard");
    }

    private boolean enroll(int userId, int courseId) {
        String sql = "INSERT INTO enrollments (user_id, course_id, status) VALUES (?, ?, 'active') ON DUPLICATE KEY UPDATE status = 'active'";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, courseId);
            statement.executeUpdate();

            int enrollmentId = getEnrollmentId(connection, userId, courseId);
            if (enrollmentId > 0) {
                createInitialFee(connection, enrollmentId, courseId);
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private void updateEnrollment(int userId, int courseId, String status) {
        String sql = "UPDATE enrollments SET status = ? WHERE user_id = ? AND course_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, userId);
            statement.setInt(3, courseId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int getEnrollmentId(Connection connection, int userId, int courseId) throws SQLException {
        String sql = "SELECT enrollment_id FROM enrollments WHERE user_id = ? AND course_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("enrollment_id");
                }
            }
        }

        return 0;
    }

    private void createInitialFee(Connection connection, int enrollmentId, int courseId) throws SQLException {
        if (feeExists(connection, enrollmentId, courseId)) {
            return;
        }

        double amount = getCourseFee(connection, courseId);
        String sql = "INSERT INTO fees (enrollment_id, course_id, amount, due_date, payment_method, status, notes) VALUES (?, ?, ?, ?, 'cash', 'pending', ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrollmentId);
            statement.setInt(2, courseId);
            statement.setDouble(3, amount);
            statement.setDate(4, Date.valueOf(LocalDate.now().plusDays(30)));
            statement.setString(5, "Auto generated after enrollment");
            statement.executeUpdate();
        }
    }

    private boolean feeExists(Connection connection, int enrollmentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM fees WHERE enrollment_id = ? AND course_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrollmentId);
            statement.setInt(2, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private double getCourseFee(Connection connection, int courseId) throws SQLException {
        String sql = "SELECT course_fee FROM courses WHERE course_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("course_fee");
                }
            }
        }

        return 0.0;
    }
}
