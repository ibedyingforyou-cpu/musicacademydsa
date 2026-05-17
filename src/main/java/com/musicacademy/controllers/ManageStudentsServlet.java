package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import com.musicacademy.model.User;
import com.musicacademy.util.PasswordUtils;
import java.io.IOException;
import java.sql.Connection;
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

@WebServlet("/admin/manageStudents")
public class ManageStudentsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) {
            return;
        }

        if ("delete".equals(request.getParameter("action"))) {
            setStudentActive(Integer.parseInt(request.getParameter("id")), false);
        }

        request.setAttribute("students", getStudents());
        request.getRequestDispatcher("/WEB-INF/pages/manageStudents.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) {
            return;
        }

        String action = request.getParameter("action");
        User user = new User();
        user.setUsername(request.getParameter("username"));
        user.setEmail(request.getParameter("email"));
        user.setPassword(request.getParameter("password"));
        user.setFirstName(request.getParameter("firstName"));
        user.setLastName(request.getParameter("lastName"));
        user.setPhone(request.getParameter("phone"));
        user.setCity(request.getParameter("city"));
        user.setRole("student");
        user.setActive(true);

        if ("edit".equals(action)) {
            user.setUserId(Integer.parseInt(request.getParameter("userId")));
            if (updateStudent(user)) {
                request.getSession().setAttribute("success", "Student updated successfully.");
            } else {
                request.getSession().setAttribute("error", "Could not update student.");
            }
        } else {
            if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
                request.getSession().setAttribute("error", "Password is required when adding a student.");
            } else if (addStudent(user)) {
                request.getSession().setAttribute("success", "Student added successfully.");
            } else {
                request.getSession().setAttribute("error", "Could not add student. Username or email may already exist.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/manageStudents");
    }

    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }

    private boolean addStudent(User user) {
        String sql = "INSERT INTO users (username, email, password, first_name, last_name, phone, city, role, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, 'student', TRUE)";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, PasswordUtils.hashPassword(user.getPassword()));
            statement.setString(4, user.getFirstName());
            statement.setString(5, user.getLastName());
            statement.setString(6, user.getPhone());
            statement.setString(7, user.getCity());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean updateStudent(User user) {
        String sql = "UPDATE users SET email = ?, first_name = ?, last_name = ?, phone = ?, city = ? WHERE user_id = ? AND role = 'student'";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getFirstName());
            statement.setString(3, user.getLastName());
            statement.setString(4, user.getPhone());
            statement.setString(5, user.getCity());
            statement.setInt(6, user.getUserId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private void setStudentActive(int userId, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE user_id = ? AND role = 'student'";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, active);
            statement.setInt(2, userId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<User> getStudents() {
        String sql = "SELECT * FROM users WHERE role = 'student' ORDER BY is_active DESC, first_name";
        List<User> students = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                User user = new User(
                        resultSet.getInt("user_id"),
                        resultSet.getString("username"),
                        resultSet.getString("email"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("phone"),
                        resultSet.getString("address"),
                        resultSet.getString("city"),
                        resultSet.getString("role"),
                        resultSet.getBoolean("is_active")
                );
                students.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return students;
    }
}
