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
    <title>Manage Courses | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy Admin</div>
    <div class="nav">
        <a href="<%=ctx%>/admin/dashboard">Dashboard</a>
        <a href="<%=ctx%>/admin/manageStudents">Students</a>
        <a href="<%=ctx%>/admin/classes">Classes</a>
        <a href="<%=ctx%>/admin/fees">Fees</a>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div><span class="eyebrow">Programs</span><h2>Course CRUD</h2></div>
        <span class="muted">Add, update, and deactivate academy courses</span>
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
        <h2 id="formTitle">Add Course</h2>
        <form class="form-grid" action="<%=ctx%>/admin/manageCourses" method="post">
            <input type="hidden" id="action" name="action" value="add">
            <input type="hidden" id="courseId" name="courseId">
            <div class="form-grid two">
                <label>Course name <input id="courseName" name="courseName" required></label>
                <label>Course code <input id="courseCode" name="courseCode" required></label>
            </div>
            <label>Description <textarea id="description" name="description"></textarea></label>
            <div class="form-grid two">
                <label>Instructor <input id="instructorName" name="instructorName" required></label>
                <label>Level
                    <select id="level" name="level">
                        <option value="beginner">Beginner</option>
                        <option value="intermediate">Intermediate</option>
                        <option value="advanced">Advanced</option>
                    </select>
                </label>
            </div>
            <div class="form-grid two">
                <label>Duration weeks <input id="durationWeeks" type="number" name="durationWeeks" required></label>
                <label>Capacity <input id="capacity" type="number" name="capacity" required></label>
            </div>
            <div class="form-grid two">
                <label>Fee <input id="courseFee" type="number" step="0.01" name="courseFee" required></label>
                <label>Start date <input id="startDate" type="date" name="startDate" required></label>
            </div>
            <label>End date <input id="endDate" type="date" name="endDate"></label>
            <div class="actions">
                <button class="btn" type="submit">Save course</button>
                <button class="btn secondary" type="button" onclick="resetForm()">Clear</button>
            </div>
        </form>
    </section>
    <br>
    <section class="panel">
        <h2>Courses</h2>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Code</th>
                    <th>Instructor</th>
                    <th>Level</th>
                    <th>Fee</th>
                    <th>Actions</th>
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
                        <td class="actions">
                            <button class="btn secondary" type="button"
                                    onclick="editCourse('<%=course.getCourseId()%>','<%=course.getCourseName().replace("'", "\\'")%>','<%=course.getCourseCode().replace("'", "\\'")%>','<%=course.getDescription() == null ? "" : course.getDescription().replace("'", "\\'")%>','<%=course.getInstructorName().replace("'", "\\'")%>','<%=course.getLevel()%>','<%=course.getDurationWeeks()%>','<%=course.getCapacity()%>','<%=course.getCourseFee()%>','<%=course.getStartDate()%>','<%=course.getEndDate() == null ? "" : course.getEndDate()%>')">Edit</button>
                            <a class="btn danger" href="<%=ctx%>/admin/manageCourses?action=delete&id=<%=course.getCourseId()%>">Delete</a>
                        </td>
                    </tr>
                <%  }
                } else { %>
                    <tr><td colspan="6">No courses found.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
</main>
<script>
function editCourse(id, name, code, description, instructor, level, duration, capacity, fee, startDate, endDate) {
    document.getElementById("formTitle").innerText = "Edit Course";
    document.getElementById("action").value = "edit";
    document.getElementById("courseId").value = id;
    document.getElementById("courseName").value = name;
    document.getElementById("courseCode").value = code;
    document.getElementById("description").value = description;
    document.getElementById("instructorName").value = instructor;
    document.getElementById("level").value = level;
    document.getElementById("durationWeeks").value = duration;
    document.getElementById("capacity").value = capacity;
    document.getElementById("courseFee").value = fee;
    document.getElementById("startDate").value = startDate;
    document.getElementById("endDate").value = endDate;
    window.scrollTo({ top: 0, behavior: "smooth" });
}
function resetForm() {
    document.getElementById("formTitle").innerText = "Add Course";
    document.querySelector("form").reset();
    document.getElementById("action").value = "add";
    document.getElementById("courseId").value = "";
}
</script>
</body>
</html>
