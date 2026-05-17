package com.musicacademy.controllers;

import com.musicacademy.config.DBConfig;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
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

@WebServlet({"/admin/fees", "/user/fees"})
public class FeeServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = String.valueOf(session.getAttribute("role"));
        if ("admin".equals(role)) {
            if ("paid".equals(request.getParameter("action"))) {
                markPaid(Integer.parseInt(request.getParameter("id")));
                response.sendRedirect(request.getContextPath() + "/admin/fees");
                return;
            }
            request.setAttribute("enrollments", getActiveEnrollments());
            request.setAttribute("fees", getAllFees());
            request.getRequestDispatcher("/WEB-INF/pages/fees.jsp").forward(request, response);
        } else {
            int userId = Integer.parseInt(String.valueOf(session.getAttribute("userId")));
            request.setAttribute("fees", getUserFees(userId));
            request.getRequestDispatcher("/WEB-INF/pages/fees.jsp").forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        createFee(request);
        response.sendRedirect(request.getContextPath() + "/admin/fees");
    }

    private void createFee(HttpServletRequest request) {
        String[] parts = request.getParameter("enrollment").split(":");
        String sql = "INSERT INTO fees (enrollment_id, course_id, amount, due_date, payment_method, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, Integer.parseInt(parts[0]));
            statement.setInt(2, Integer.parseInt(parts[1]));
            statement.setDouble(3, Double.parseDouble(request.getParameter("amount")));
            statement.setDate(4, Date.valueOf(request.getParameter("dueDate")));
            statement.setString(5, request.getParameter("paymentMethod"));
            statement.setString(6, request.getParameter("status"));
            statement.setString(7, request.getParameter("notes"));
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void markPaid(int feeId) {
        String sql = "UPDATE fees SET status = 'paid', payment_date = CURDATE(), transaction_id = ? WHERE fee_id = ?";

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "TXN-" + System.currentTimeMillis());
            statement.setInt(2, feeId);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<Map<String, Object>> getActiveEnrollments() {
        String sql = "SELECT e.enrollment_id, e.course_id, u.first_name, u.last_name, c.course_name FROM enrollments e JOIN users u ON e.user_id = u.user_id JOIN courses c ON e.course_id = c.course_id WHERE e.status = 'active' ORDER BY u.first_name, c.course_name";
        List<Map<String, Object>> enrollments = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> item = new HashMap<>();
                item.put("enrollmentId", rs.getInt("enrollment_id"));
                item.put("courseId", rs.getInt("course_id"));
                item.put("label", rs.getString("first_name") + " " + rs.getString("last_name") + " - " + rs.getString("course_name"));
                enrollments.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return enrollments;
    }

    private List<Map<String, Object>> getAllFees() {
        String sql = "SELECT f.*, u.first_name, u.last_name, c.course_name FROM fees f JOIN enrollments e ON f.enrollment_id = e.enrollment_id JOIN users u ON e.user_id = u.user_id JOIN courses c ON f.course_id = c.course_id ORDER BY f.status, f.due_date";
        return getFees(sql, 0);
    }

    private List<Map<String, Object>> getUserFees(int userId) {
        String sql = "SELECT f.*, u.first_name, u.last_name, c.course_name FROM fees f JOIN enrollments e ON f.enrollment_id = e.enrollment_id JOIN users u ON e.user_id = u.user_id JOIN courses c ON f.course_id = c.course_id WHERE e.user_id = ? ORDER BY f.status, f.due_date";
        return getFees(sql, userId);
    }

    private List<Map<String, Object>> getFees(String sql, int userId) {
        List<Map<String, Object>> fees = new ArrayList<>();

        try (Connection connection = DBConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (userId > 0) {
                statement.setInt(1, userId);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("feeId", rs.getInt("fee_id"));
                    item.put("student", rs.getString("first_name") + " " + rs.getString("last_name"));
                    item.put("courseName", rs.getString("course_name"));
                    item.put("amount", rs.getDouble("amount"));
                    item.put("dueDate", rs.getDate("due_date"));
                    item.put("paymentDate", rs.getDate("payment_date"));
                    item.put("method", rs.getString("payment_method"));
                    item.put("status", rs.getString("status"));
                    item.put("notes", rs.getString("notes"));
                    fees.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return fees;
    }
}
