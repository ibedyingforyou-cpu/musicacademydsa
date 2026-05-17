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
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin/manageCourses")
public class ManageCoursesServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            int courseId = Integer.parseInt(request.getParameter("id"));
            boolean deleted = deleteCourse(courseId);
            request.getSession().setAttribute(deleted ? "success" : "error",
                    deleted ? "Course deleted successfully." : "Could not delete course.");
            response.sendRedirect(request.getContextPath() + "/admin/manageCourses");
            return;
        }

        request.setAttribute("courses", getAllCourses());
        request.getRequestDispatcher("/WEB-INF/pages/manageCourses.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        Course course = new Course();

        course.setCourseName(request.getParameter("courseName"));
        course.setCourseCode(request.getParameter("courseCode"));
        course.setDescription(request.getParameter("description"));
        course.setInstructorName(request.getParameter("instructorName"));
        course.setDurationWeeks(Integer.parseInt(request.getParameter("durationWeeks")));
        course.setLevel(request.getParameter("level"));
        course.setCapacity(Integer.parseInt(request.getParameter("capacity")));
        course.setCourseFee(Double.parseDouble(request.getParameter("courseFee")));
        course.setStartDate(Date.valueOf(request.getParameter("startDate")));
        if (request.getParameter("endDate") != null && !request.getParameter("endDate").isEmpty()) {
            course.setEndDate(Date.valueOf(request.getParameter("endDate")));
        }
        course.setActive(true);

        if ("add".equals(action)) {
            if (addCourse(course)) {
                request.getSession().setAttribute("success", "Course added successfully.");
            } else {
                request.getSession().setAttribute("error", "Failed to add course. Course code may already exist.");
            }
        } else if ("edit".equals(action)) {
            course.setCourseId(Integer.parseInt(request.getParameter("courseId")));
            if (updateCourse(course)) {
                request.getSession().setAttribute("success", "Course updated successfully.");
            } else {
                request.getSession().setAttribute("error", "Failed to update course.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/manageCourses");
    }

    private boolean addCourse(Course course) {
        String sql = "INSERT INTO courses (course_name, course_code, description, instructor_name, duration_weeks, level, capacity, course_fee, start_date, end_date, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindCourse(statement, course);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean updateCourse(Course course) {
        String sql = "UPDATE courses SET course_name = ?, course_code = ?, description = ?, instructor_name = ?, duration_weeks = ?, level = ?, capacity = ?, course_fee = ?, start_date = ?, end_date = ?, is_active = ? WHERE course_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindCourse(statement, course);
            statement.setInt(12, course.getCourseId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean deleteCourse(int courseId) {
        String sql = "UPDATE courses SET is_active = FALSE WHERE course_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private List<Course> getAllCourses() {
        String sql = "SELECT * FROM courses WHERE is_active = TRUE ORDER BY course_name";
        List<Course> courses = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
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
                course.setActive(resultSet.getBoolean("is_active"));
                courses.add(course);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return courses;
    }

    private void bindCourse(PreparedStatement statement, Course course) throws SQLException {
        statement.setString(1, course.getCourseName());
        statement.setString(2, course.getCourseCode());
        statement.setString(3, course.getDescription());
        statement.setString(4, course.getInstructorName());
        statement.setInt(5, course.getDurationWeeks());
        statement.setString(6, course.getLevel());
        statement.setInt(7, course.getCapacity());
        statement.setDouble(8, course.getCourseFee());
        statement.setDate(9, course.getStartDate());
        statement.setDate(10, course.getEndDate());
        statement.setBoolean(11, course.isActive());
    }
}
