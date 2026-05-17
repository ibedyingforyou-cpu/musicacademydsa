<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    String role = String.valueOf(session.getAttribute("role"));
    List<Map<String, Object>> fees = (List<Map<String, Object>>) request.getAttribute("fees");
    List<Map<String, Object>> enrollments = (List<Map<String, Object>>) request.getAttribute("enrollments");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Fees | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy</div>
    <div class="nav">
        <a href="<%=ctx%>/<%="admin".equals(role) ? "admin" : "user"%>/dashboard">Dashboard</a>
        <a href="<%=ctx%>/<%="admin".equals(role) ? "admin" : "user"%>/classes">Classes</a>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div>
            <span class="eyebrow">Payments</span>
            <h2><%="admin".equals(role) ? "Fee Management" : "My Fees"%></h2>
        </div>
    </div>
    <% if ("admin".equals(role)) { %>
    <section class="panel">
        <h2>Create Fee</h2>
        <form class="form-grid" action="<%=ctx%>/admin/fees" method="post">
            <label>Enrollment
                <select name="enrollment" required>
                    <% if (enrollments != null) {
                        for (Map<String, Object> enrollment : enrollments) { %>
                        <option value="<%=enrollment.get("enrollmentId")%>:<%=enrollment.get("courseId")%>"><%=enrollment.get("label")%></option>
                    <%  }
                    } %>
                </select>
            </label>
            <div class="form-grid two">
                <label>Amount <input type="number" step="0.01" name="amount" required></label>
                <label>Due date <input type="date" name="dueDate" required></label>
            </div>
            <div class="form-grid two">
                <label>Status
                    <select name="status"><option value="pending">Pending</option><option value="paid">Paid</option><option value="overdue">Overdue</option></select>
                </label>
                <label>Method
                    <select name="paymentMethod"><option value="cash">Cash</option><option value="card">Card</option><option value="bank_transfer">Bank Transfer</option><option value="cheque">Cheque</option></select>
                </label>
            </div>
            <label>Notes <textarea name="notes"></textarea></label>
            <button class="btn" type="submit">Add fee</button>
        </form>
    </section>
    <br>
    <% } %>
    <section class="panel">
        <h2>Fee Records</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Student</th><th>Course</th><th>Amount</th><th>Due</th><th>Paid On</th><th>Method</th><th>Status</th><% if ("admin".equals(role)) { %><th>Action</th><% } %></tr></thead>
                <tbody>
                <% if (fees != null && !fees.isEmpty()) {
                    for (Map<String, Object> fee : fees) { %>
                    <tr>
                        <td><%=fee.get("student")%></td>
                        <td><%=fee.get("courseName")%></td>
                        <td>Rs. <%=fee.get("amount")%></td>
                        <td><%=fee.get("dueDate")%></td>
                        <td><%=fee.get("paymentDate") == null ? "" : fee.get("paymentDate")%></td>
                        <td><%=fee.get("method")%></td>
                        <td><span class="pill status-<%=fee.get("status")%>"><%=fee.get("status")%></span></td>
                        <% if ("admin".equals(role)) { %>
                            <td>
                                <% if (!"paid".equals(fee.get("status"))) { %>
                                    <a class="btn secondary" href="<%=ctx%>/admin/fees?action=paid&id=<%=fee.get("feeId")%>">Mark paid</a>
                                <% } %>
                            </td>
                        <% } %>
                    </tr>
                <%  }
                } else { %>
                    <tr><td colspan="<%="admin".equals(role) ? "8" : "7"%>">No fee records found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
