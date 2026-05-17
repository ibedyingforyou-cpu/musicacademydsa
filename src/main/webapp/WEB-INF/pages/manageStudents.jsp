<%@ page import="java.util.List" %>
<%@ page import="com.musicacademy.model.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    List<User> students = (List<User>) request.getAttribute("students");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Students | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy Admin</div>
    <div class="nav">
        <a href="<%=ctx%>/admin/dashboard">Dashboard</a>
        <a href="<%=ctx%>/admin/manageCourses">Courses</a>
        <a href="<%=ctx%>/admin/classes">Classes</a>
        <a href="<%=ctx%>/admin/fees">Fees</a>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div><span class="eyebrow">People</span><h2>Student CRUD</h2></div>
        <span class="muted">Create, update, and deactivate student accounts</span>
    </div>
    <% if (session.getAttribute("success") != null) { %>
        <div class="alert success"><%=session.getAttribute("success")%></div>
        <% session.removeAttribute("success"); %>
    <% } %>
    <% if (session.getAttribute("error") != null) { %>
        <div class="alert error"><%=session.getAttribute("error")%></div>
        <% session.removeAttribute("error"); %>
    <% } %>
    <section class="panel">
        <h2 id="formTitle">Add Student</h2>
        <form class="form-grid" action="<%=ctx%>/admin/manageStudents" method="post">
            <input type="hidden" id="action" name="action" value="add">
            <input type="hidden" id="userId" name="userId">
            <div class="form-grid two">
                <label>First name <input id="firstName" name="firstName" required></label>
                <label>Last name <input id="lastName" name="lastName" required></label>
            </div>
            <div class="form-grid two">
                <label>Username <input id="username" name="username" required></label>
                <label>Email <input id="email" type="email" name="email" required></label>
            </div>
            <div class="form-grid two">
                <label>Password <input id="password" type="password" name="password"></label>
                <label>Phone <input id="phone" name="phone"></label>
            </div>
            <label>City <input id="city" name="city"></label>
            <div class="actions">
                <button class="btn" type="submit">Save student</button>
                <button class="btn secondary" type="button" onclick="resetForm()">Clear</button>
            </div>
        </form>
    </section>
    <br>
    <section class="panel">
        <h2>Students</h2>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>City</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <% if (students != null && !students.isEmpty()) {
                    for (User student : students) { %>
                    <tr>
                        <td><strong><%=student.getFullName()%></strong></td>
                        <td><%=student.getUsername()%></td>
                        <td><%=student.getEmail()%></td>
                        <td><%=student.getPhone() == null ? "" : student.getPhone()%></td>
                        <td><%=student.getCity() == null ? "" : student.getCity()%></td>
                        <td><span class="pill"><%=student.isActive() ? "active" : "inactive"%></span></td>
                        <td class="actions">
                            <button class="btn secondary" type="button"
                                    onclick="editStudent('<%=student.getUserId()%>','<%=student.getFirstName().replace("'", "\\'")%>','<%=student.getLastName().replace("'", "\\'")%>','<%=student.getUsername().replace("'", "\\'")%>','<%=student.getEmail().replace("'", "\\'")%>','<%=student.getPhone() == null ? "" : student.getPhone().replace("'", "\\'")%>','<%=student.getCity() == null ? "" : student.getCity().replace("'", "\\'")%>')">Edit</button>
                            <a class="btn danger" href="<%=ctx%>/admin/manageStudents?action=delete&id=<%=student.getUserId()%>">Deactivate</a>
                        </td>
                    </tr>
                <%  }
                } else { %>
                    <tr><td colspan="7">No students found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
<script>
function editStudent(id, firstName, lastName, username, email, phone, city) {
    document.getElementById("formTitle").innerText = "Edit Student";
    document.getElementById("action").value = "edit";
    document.getElementById("userId").value = id;
    document.getElementById("firstName").value = firstName;
    document.getElementById("lastName").value = lastName;
    document.getElementById("username").value = username;
    document.getElementById("username").readOnly = true;
    document.getElementById("email").value = email;
    document.getElementById("password").required = false;
    document.getElementById("phone").value = phone;
    document.getElementById("city").value = city;
    window.scrollTo({ top: 0, behavior: "smooth" });
}
function resetForm() {
    document.getElementById("formTitle").innerText = "Add Student";
    document.querySelector("form").reset();
    document.getElementById("action").value = "add";
    document.getElementById("userId").value = "";
    document.getElementById("username").readOnly = false;
}
</script>
</body>
</html>
