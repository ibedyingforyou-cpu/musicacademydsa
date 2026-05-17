package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import com.musicacademy.model.Course;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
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

@WebServlet({"/admin/classes", "/user/classes"})
public class ClassScheduleServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = String.valueOf(session.getAttribute("role"));
        if ("admin".equals(role) && "delete".equals(request.getParameter("action"))) {
            deleteClass(Integer.parseInt(request.getParameter("id")));
            response.sendRedirect(request.getContextPath() + "/admin/classes");
            return;
        }

        request.setAttribute("courses", getCourses());
        if ("admin".equals(role)) {
            request.setAttribute("classes", getAdminClasses());
        } else {
            int userId = Integer.parseInt(String.valueOf(session.getAttribute("userId")));
            request.setAttribute("classes", getUserClasses(userId));
        }
        request.getRequestDispatcher("/WEB-INF/pages/classes.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        saveClass(request);
        response.sendRedirect(request.getContextPath() + "/admin/classes");
    }

    private void saveClass(HttpServletRequest request) {
        String action = request.getParameter("action");
        String sql = "edit".equals(action)
                ? "UPDATE classes SET course_id = ?, class_date = ?, class_time = ?, venue = ?, instructor = ?, notes = ? WHERE class_id = ?"
                : "INSERT INTO classes (course_id, class_date, class_time, venue, instructor, notes) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, Integer.parseInt(request.getParameter("courseId")));
            statement.setDate(2, Date.valueOf(request.getParameter("classDate")));
            statement.setTime(3, Time.valueOf(request.getParameter("classTime") + ":00"));
            statement.setString(4, request.getParameter("venue"));
            statement.setString(5, request.getParameter("instructor"));
            statement.setString(6, request.getParameter("notes"));
            if ("edit".equals(action)) {
                statement.setInt(7, Integer.parseInt(request.getParameter("classId")));
            }
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteClass(int classId) {
        String sql = "DELETE FROM classes WHERE class_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, classId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<Map<String, Object>> getAdminClasses() {
        String sql = "SELECT cl.*, c.course_name FROM classes cl JOIN courses c ON cl.course_id = c.course_id ORDER BY cl.class_date DESC, cl.class_time DESC";
        return getClasses(sql, 0);
    }

    private List<Map<String, Object>> getUserClasses(int userId) {
        String sql = "SELECT DISTINCT cl.*, c.course_name FROM classes cl JOIN courses c ON cl.course_id = c.course_id JOIN enrollments e ON e.course_id = c.course_id WHERE e.user_id = ? AND e.status = 'active' ORDER BY cl.class_date, cl.class_time";
        return getClasses(sql, userId);
    }

    private List<Map<String, Object>> getClasses(String sql, int userId) {
        List<Map<String, Object>> classes = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (userId > 0) {
                statement.setInt(1, userId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("classId", rs.getInt("class_id"));
                    item.put("courseId", rs.getInt("course_id"));
                    item.put("courseName", rs.getString("course_name"));
                    item.put("classDate", rs.getDate("class_date"));
                    item.put("classTime", rs.getTime("class_time"));
                    item.put("venue", rs.getString("venue"));
                    item.put("instructor", rs.getString("instructor"));
                    item.put("notes", rs.getString("notes"));
                    classes.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return classes;
    }

    private List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE is_active = TRUE ORDER BY course_name";

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                courses.add(new Course(rs.getInt("course_id"), rs.getString("course_name"),
                        rs.getString("course_code"), rs.getString("description"),
                        rs.getString("instructor_name"), rs.getInt("duration_weeks"),
                        rs.getString("level"), rs.getInt("capacity"), rs.getDouble("course_fee")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }
}
