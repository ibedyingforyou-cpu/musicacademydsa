<%@ page import="java.util.List" %>
<%@ page import="com.musicacademy.model.Course" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    List<Course> courses = (List<Course>) request.getAttribute("courses");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy Admin</div>
    <div class="nav">
        <a href="<%=ctx%>/admin/dashboard">Dashboard</a>
        <a href="<%=ctx%>/admin/manageCourses">Courses</a>
        <a href="<%=ctx%>/admin/manageStudents">Students</a>
        <a href="<%=ctx%>/admin/classes">Classes</a>
        <a href="<%=ctx%>/admin/fees">Fees</a>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div>
            <span class="eyebrow">Control Room</span>
            <h2>Admin Dashboard</h2>
            <p class="muted">Welcome, <%=session.getAttribute("fullName")%></p>
        </div>
        <a class="btn" href="<%=ctx%>/admin/manageCourses">Manage courses</a>
    </div>
    <div class="grid">
        <div class="card stat blue">Courses <strong><%=request.getAttribute("courseCount")%></strong><span>Active programs</span></div>
        <div class="card stat green">Students <strong><%=request.getAttribute("studentCount")%></strong><span>Active learners</span></div>
        <div class="card stat amber">Enrollments <strong><%=request.getAttribute("enrollmentCount")%></strong><span>Current seats</span></div>
        <div class="card stat rose">Pending Fees <strong><%=request.getAttribute("pendingFeeCount")%></strong><span>Need follow-up</span></div>
    </div>
    <br>
    <div class="quick-grid">
        <a class="quick-card" href="<%=ctx%>/admin/manageCourses"><strong>Course Studio</strong><span>Create and tune programs</span></a>
        <a class="quick-card" href="<%=ctx%>/admin/manageStudents"><strong>Student Desk</strong><span>Manage learner records</span></a>
        <a class="quick-card" href="<%=ctx%>/admin/classes"><strong>Class Planner</strong><span>Schedule sessions</span></a>
        <a class="quick-card" href="<%=ctx%>/admin/fees"><strong>Finance Board</strong><span>Track dues and payments</span></a>
    </div>
    <br>
    <section class="panel">
        <div class="section-head">
            <h2>Current Courses</h2>
            <a class="btn secondary" href="<%=ctx%>/admin/manageStudents">Manage students</a>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Course</th>
                    <th>Code</th>
                    <th>Instructor</th>
                    <th>Level</th>
                    <th>Fee</th>
                </tr>
                </thead>
                <tbody>
                <% if (courses != null && !courses.isEmpty()) {
                    for (Course course : courses) { %>
                    <tr>
                        <td><strong><%=course.getCourseName()%></strong><br><span class="muted"><%=course.getDescription()%></span></td>
                        <td><%=course.getCourseCode()%></td>
                        <td><%=course.getInstructorName()%></td>
                        <td><span class="pill"><%=course.getLevel()%></span></td>
                        <td>Rs. <%=course.getCourseFee()%></td>
                    </tr>
                <%  }
                } else { %>
                    <tr><td colspan="5">No active courses found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
</body>
</html>
