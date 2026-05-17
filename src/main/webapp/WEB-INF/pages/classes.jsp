<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.musicacademy.model.Course" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    String role = String.valueOf(session.getAttribute("role"));
    List<Map<String, Object>> classes = (List<Map<String, Object>>) request.getAttribute("classes");
    List<Course> courses = (List<Course>) request.getAttribute("courses");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Class Schedule | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy</div>
    <div class="nav">
        <a href="<%=ctx%>/<%="admin".equals(role) ? "admin" : "user"%>/dashboard">Dashboard</a>
        <% if ("admin".equals(role)) { %>
            <a href="<%=ctx%>/admin/manageCourses">Courses</a>
            <a href="<%=ctx%>/admin/fees">Fees</a>
        <% } else { %>
            <a href="<%=ctx%>/user/fees">Fees</a>
        <% } %>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div>
            <span class="eyebrow">Schedule</span>
            <h2><%="admin".equals(role) ? "Manage Classes" : "My Class Schedule"%></h2>
        </div>
    </div>
    <% if ("admin".equals(role)) { %>
    <section class="panel">
        <h2 id="formTitle">Add Class</h2>
        <form class="form-grid" action="<%=ctx%>/admin/classes" method="post">
            <input type="hidden" id="action" name="action" value="add">
            <input type="hidden" id="classId" name="classId">
            <label>Course
                <select id="courseId" name="courseId" required>
                    <% for (Course course : courses) { %>
                        <option value="<%=course.getCourseId()%>"><%=course.getCourseName()%></option>
                    <% } %>
                </select>
            </label>
            <div class="form-grid two">
                <label>Date <input id="classDate" type="date" name="classDate" required></label>
                <label>Time <input id="classTime" type="time" name="classTime" required></label>
            </div>
            <div class="form-grid two">
                <label>Venue <input id="venue" name="venue"></label>
                <label>Instructor <input id="instructor" name="instructor"></label>
            </div>
            <label>Notes <textarea id="notes" name="notes"></textarea></label>
            <button class="btn" type="submit">Save class</button>
        </form>
    </section>
    <br>
    <% } %>
    <section class="panel">
        <h2>Classes</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Course</th><th>Date</th><th>Time</th><th>Venue</th><th>Instructor</th><th>Notes</th><% if ("admin".equals(role)) { %><th>Actions</th><% } %></tr></thead>
                <tbody>
                <% if (classes != null && !classes.isEmpty()) {
                    for (Map<String, Object> item : classes) { %>
                    <tr>
                        <td><strong><%=item.get("courseName")%></strong></td>
                        <td><%=item.get("classDate")%></td>
                        <td><%=item.get("classTime")%></td>
                        <td><%=item.get("venue") == null ? "" : item.get("venue")%></td>
                        <td><%=item.get("instructor") == null ? "" : item.get("instructor")%></td>
                        <td><%=item.get("notes") == null ? "" : item.get("notes")%></td>
                        <% if ("admin".equals(role)) { %>
                            <td><a class="btn danger" href="<%=ctx%>/admin/classes?action=delete&id=<%=item.get("classId")%>">Delete</a></td>
                        <% } %>
                    </tr>
                <%  }
                } else { %>
                    <tr><td colspan="<%="admin".equals(role) ? "7" : "6"%>">No classes found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
