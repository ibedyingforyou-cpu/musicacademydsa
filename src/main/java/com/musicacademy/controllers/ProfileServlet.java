package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import com.musicacademy.model.User;
import com.musicacademy.util.PasswordUtils;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = Integer.parseInt(String.valueOf(session.getAttribute("userId")));
        request.setAttribute("profile", getUser(userId));
        request.getRequestDispatcher("/WEB-INF/pages/profile.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int userId = Integer.parseInt(String.valueOf(session.getAttribute("userId")));
        String action = request.getParameter("action");
        boolean ok;

        if ("password".equals(action)) {
            ok = updatePassword(userId, request.getParameter("newPassword"));
        } else {
            ok = updateProfile(userId, request.getParameter("email"), request.getParameter("firstName"),
                    request.getParameter("lastName"), request.getParameter("phone"), request.getParameter("address"),
                    request.getParameter("city"));
            if (ok) {
                session.setAttribute("fullName", request.getParameter("firstName") + " " + request.getParameter("lastName"));
                session.setAttribute("email", request.getParameter("email"));
            }
        }

        session.setAttribute(ok ? "success" : "error", ok ? "Profile saved successfully." : "Profile could not be saved.");
        response.sendRedirect(request.getContextPath() + "/profile");
    }

    private User getUser(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("email"),
                            rs.getString("first_name"), rs.getString("last_name"), rs.getString("phone"),
                            rs.getString("address"), rs.getString("city"), rs.getString("role"),
                            rs.getBoolean("is_active"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private boolean updateProfile(int userId, String email, String firstName, String lastName, String phone,
                                  String address, String city) {
        String sql = "UPDATE users SET email = ?, first_name = ?, last_name = ?, phone = ?, address = ?, city = ? WHERE user_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, firstName);
            statement.setString(3, lastName);
            statement.setString(4, phone);
            statement.setString(5, address);
            statement.setString(6, city);
            statement.setInt(7, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean updatePassword(int userId, String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, PasswordUtils.hashPassword(password));
            statement.setInt(2, userId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
