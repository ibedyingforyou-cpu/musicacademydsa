package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import com.musicacademy.model.Course;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet({"/admin/dashboard", "/user/dashboard"})
public class DashboardServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = String.valueOf(session.getAttribute("role"));
        if ("admin".equals(role)) {
            request.setAttribute("courseCount", count("courses", "is_active = TRUE"));
            request.setAttribute("studentCount", count("users", "role = 'student' AND is_active = TRUE"));
            request.setAttribute("enrollmentCount", count("enrollments", "status = 'active'"));
            request.setAttribute("pendingFeeCount", count("fees", "status IN ('pending', 'overdue')"));
            request.setAttribute("courses", getAllCourses());
            request.getRequestDispatcher("/WEB-INF/pages/admin-dashboard.jsp").forward(request, response);
        } else {
            int userId = Integer.parseInt(String.valueOf(session.getAttribute("userId")));
            request.setAttribute("courses", getAllCourses());
            request.setAttribute("myCourses", getUserCourses(userId));
            request.setAttribute("myEnrollments", getUserEnrollments(userId));
            request.setAttribute("myClasses", getUserClasses(userId));
            request.setAttribute("myFees", getUserFees(userId));
            request.getRequestDispatcher("/WEB-INF/pages/user-dashboard.jsp").forward(request, response);
        }
    }

    private int count(String table, String whereClause) {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + whereClause;

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private List<Course> getAllCourses() {
        String sql = "SELECT * FROM courses WHERE is_active = TRUE ORDER BY course_name";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                courses.add(mapCourse(resultSet));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    private List<Course> getUserCourses(int userId) {
        String sql = "SELECT c.* FROM courses c INNER JOIN enrollments e ON c.course_id = e.course_id WHERE e.user_id = ? AND e.status = 'active' ORDER BY e.enrollment_date DESC";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    courses.add(mapCourse(resultSet));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    private Course mapCourse(ResultSet resultSet) throws SQLException {
        Course course = new Course(
                resultSet.getInt("course_id"),
                resultSet.getString("course_name"),
                resultSet.getString("course_code"),
                resultSet.getString("description"),
                resultSet.getString("instructor_name"),
                resultSet.getInt("duration_weeks"),
                resultSet.getString("level"),
                resultSet.getInt("capacity"),
                resultSet.getDouble("course_fee")
        );
        course.setStartDate(resultSet.getDate("start_date"));
        course.setEndDate(resultSet.getDate("end_date"));
        return course;
    }

    private List<Map<String, Object>> getUserEnrollments(int userId) {
        String sql = "SELECT e.enrollment_id, e.enrollment_date, e.status, e.attendance_count, e.performance_score, c.course_name, c.course_code, c.instructor_name, c.level, c.course_fee FROM enrollments e JOIN courses c ON e.course_id = c.course_id WHERE e.user_id = ? ORDER BY e.enrollment_date DESC";
        List<Map<String, Object>> enrollments = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("enrollmentId", resultSet.getInt("enrollment_id"));
                    item.put("enrollmentDate", resultSet.getTimestamp("enrollment_date"));
                    item.put("status", resultSet.getString("status"));
                    item.put("attendanceCount", resultSet.getInt("attendance_count"));
                    item.put("performanceScore", resultSet.getObject("performance_score"));
                    item.put("courseName", resultSet.getString("course_name"));
                    item.put("courseCode", resultSet.getString("course_code"));
                    item.put("instructorName", resultSet.getString("instructor_name"));
                    item.put("level", resultSet.getString("level"));
                    item.put("courseFee", resultSet.getDouble("course_fee"));
                    enrollments.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enrollments;
    }

    private List<Map<String, Object>> getUserClasses(int userId) {
        String sql = "SELECT DISTINCT cl.class_id, cl.class_date, cl.class_time, cl.venue, cl.instructor, cl.notes, c.course_name FROM classes cl JOIN courses c ON cl.course_id = c.course_id JOIN enrollments e ON e.course_id = c.course_id WHERE e.user_id = ? AND e.status = 'active' ORDER BY cl.class_date, cl.class_time";
        List<Map<String, Object>> classes = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("courseName", resultSet.getString("course_name"));
                    item.put("classDate", resultSet.getDate("class_date"));
                    item.put("classTime", resultSet.getTime("class_time"));
                    item.put("venue", resultSet.getString("venue"));
                    item.put("instructor", resultSet.getString("instructor"));
                    item.put("notes", resultSet.getString("notes"));
                    classes.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return classes;
    }

    private List<Map<String, Object>> getUserFees(int userId) {
        String sql = "SELECT f.fee_id, f.amount, f.due_date, f.payment_date, f.payment_method, f.status, f.notes, c.course_name FROM fees f JOIN enrollments e ON f.enrollment_id = e.enrollment_id JOIN courses c ON f.course_id = c.course_id WHERE e.user_id = ? ORDER BY f.status, f.due_date";
        List<Map<String, Object>> fees = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("courseName", resultSet.getString("course_name"));
                    item.put("amount", resultSet.getDouble("amount"));
                    item.put("dueDate", resultSet.getDate("due_date"));
                    item.put("paymentDate", resultSet.getDate("payment_date"));
                    item.put("method", resultSet.getString("payment_method"));
                    item.put("status", resultSet.getString("status"));
                    item.put("notes", resultSet.getString("notes"));
                    fees.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fees;
    }
}
