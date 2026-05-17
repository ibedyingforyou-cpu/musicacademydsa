package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import com.musicacademy.model.User;
import com.musicacademy.util.PasswordUtils;
import com.musicacademy.util.Validator;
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

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String phone = request.getParameter("phone");
        String city = request.getParameter("city");

        if (!Validator.isValidUsername(username)) {
            forwardRegister(request, response, "Username must be 4+ characters (alphanumeric and underscore only)");
            return;
        }

        if (!Validator.isValidEmail(email)) {
            forwardRegister(request, response, "Please enter a valid email address");
            return;
        }

        if (!Validator.isValidPassword(password)) {
            forwardRegister(request, response, "Password must be at least 6 characters long");
            return;
        }

        if (!password.equals(confirmPassword)) {
            forwardRegister(request, response, "Passwords do not match");
            return;
        }

        if (!Validator.isValidName(firstName) || !Validator.isValidName(lastName)) {
            forwardRegister(request, response, "First and last name must contain only letters");
            return;
        }

        if (!Validator.isValidPhone(phone)) {
            forwardRegister(request, response, "Phone number must be 10 digits");
            return;
        }

        if (valueExists("username", username)) {
            forwardRegister(request, response, "Username already exists");
            return;
        }

        if (valueExists("email", email)) {
            forwardRegister(request, response, "Email already registered");
            return;
        }

        User newUser = new User();
        newUser.setUsername(username);
        newUser.setEmail(email);
        newUser.setPassword(password);
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName);
        newUser.setPhone(phone);
        newUser.setCity(city);
        newUser.setRole("student");
        newUser.setActive(true);

        if (addUser(newUser)) {
            request.setAttribute("success", "Registration successful. Please login now.");
            request.getRequestDispatcher("/WEB-INF/pages/login.jsp").forward(request, response);
        } else {
            forwardRegister(request, response, "Registration failed. Please try again.");
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/pages/register.jsp").forward(request, response);
    }

    private void forwardRegister(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/WEB-INF/pages/register.jsp").forward(request, response);
    }

    private boolean addUser(User user) {
        String sql = "INSERT INTO users (username, email, password, first_name, last_name, phone, city, role, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getEmail());
            statement.setString(3, PasswordUtils.hashPassword(user.getPassword()));
            statement.setString(4, user.getFirstName());
            statement.setString(5, user.getLastName());
            statement.setString(6, user.getPhone());
            statement.setString(7, user.getCity());
            statement.setString(8, user.getRole());
            statement.setBoolean(9, user.isActive());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private boolean valueExists(String columnName, String value) {
        if (!"username".equals(columnName) && !"email".equals(columnName)) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM users WHERE " + columnName + " = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, value);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
