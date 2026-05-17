<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.musicacademy.model.Course" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    List<Course> courses = (List<Course>) request.getAttribute("courses");
    List<Course> myCourses = (List<Course>) request.getAttribute("myCourses");
    List<Map<String, Object>> myEnrollments = (List<Map<String, Object>>) request.getAttribute("myEnrollments");
    List<Map<String, Object>> myClasses = (List<Map<String, Object>>) request.getAttribute("myClasses");
    List<Map<String, Object>> myFees = (List<Map<String, Object>>) request.getAttribute("myFees");
%>
<!DOCTYPE html>
<html>
<head>
    <title>User Dashboard | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy</div>
    <div class="nav">
        <a href="<%=ctx%>/user/dashboard">Dashboard</a>
        <a href="<%=ctx%>/user/classes">Classes</a>
        <a href="<%=ctx%>/user/fees">Fees</a>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div>
            <span class="eyebrow">Learning Space</span>
            <h2>Student Dashboard</h2>
            <p class="muted">Welcome, <%=session.getAttribute("fullName")%></p>
        </div>
    </div>
    <div class="quick-grid">
        <a class="quick-card" href="<%=ctx%>/user/classes"><strong>My Classes</strong><span>See upcoming sessions</span></a>
        <a class="quick-card" href="<%=ctx%>/user/fees"><strong>My Fees</strong><span>Review dues and payments</span></a>
        <a class="quick-card" href="<%=ctx%>/profile"><strong>Profile</strong><span>Update your details</span></a>
    </div>
    <% if (session.getAttribute("success") != null) { %>
        <div class="alert success"><%=session.getAttribute("success")%></div>
        <% session.removeAttribute("success"); %>
    <% } %>
    <% if (session.getAttribute("error") != null) { %>
        <div class="alert error"><%=session.getAttribute("error")%></div>
        <% session.removeAttribute("error"); %>
    <% } %>
    <br>
    <section class="panel">
        <div class="section-head">
            <div>
                <span class="eyebrow">Enrollment Summary</span>
                <h2>Everything After Enrollment</h2>
            </div>
            <span class="muted">Courses, fee status, and class schedule in one view</span>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Course</th>
                    <th>Instructor</th>
                    <th>Level</th>
                    <th>Fee</th>
                    <th>Status</th>
                    <th>Joined</th>
                </tr>
                </thead>
                <tbody>
                <% if (myEnrollments != null && !myEnrollments.isEmpty()) {
                    for (Map<String, Object> enrollment : myEnrollments) { %>
                    <tr>
                        <td><strong><%=enrollment.get("courseName")%></strong><br><span class="muted"><%=enrollment.get("courseCode")%></span></td>
                        <td><%=enrollment.get("instructorName")%></td>
                        <td><span class="pill"><%=enrollment.get("level")%></span></td>
                        <td>Rs. <%=enrollment.get("courseFee")%></td>
                        <td><span class="pill status-<%=enrollment.get("status")%>"><%=enrollment.get("status")%></span></td>
                        <td><%=enrollment.get("enrollmentDate")%></td>
                    </tr>
                <%  }
                } else { %>
                    <tr><td colspan="6">No enrollment records yet.</td></tr>
                <% } %>
                </tbody>
            </table>
        </div>
    </section>
    <br>
    <section class="panel">
        <h2>My Courses</h2>
        <div class="grid">
            <% if (myCourses != null && !myCourses.isEmpty()) {
                for (Course course : myCourses) { %>
                <div class="card">
                    <span class="pill"><%=course.getLevel()%></span>
                    <h3><%=course.getCourseName()%></h3>
                    <p class="muted"><%=course.getDescription()%></p>
                    <form action="<%=ctx%>/user/enrollment" method="post">
                        <input type="hidden" name="courseId" value="<%=course.getCourseId()%>">
                        <input type="hidden" name="action" value="drop">
                        <button class="btn danger" type="submit">Drop course</button>
                    </form>
                </div>
            <%  }
            } else { %>
                <div class="card"><h3>No enrollments yet</h3><p class="muted">Choose a course below to begin.</p></div>
            <% } %>
        </div>
    </section>
    <br>
    <div class="split">
        <section class="panel">
            <div class="section-head">
                <h2>Upcoming Classes</h2>
                <a class="btn secondary" href="<%=ctx%>/user/classes">Open classes</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Course</th><th>Date</th><th>Time</th><th>Venue</th></tr></thead>
                    <tbody>
                    <% if (myClasses != null && !myClasses.isEmpty()) {
                        for (Map<String, Object> item : myClasses) { %>
                        <tr>
                            <td><strong><%=item.get("courseName")%></strong><br><span class="muted"><%=item.get("instructor") == null ? "" : item.get("instructor")%></span></td>
                            <td><%=item.get("classDate")%></td>
                            <td><%=item.get("classTime")%></td>
                            <td><%=item.get("venue") == null ? "" : item.get("venue")%></td>
                        </tr>
                    <%  }
                    } else { %>
                        <tr><td colspan="4">No classes scheduled yet for your enrolled courses.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </section>
        <section class="panel">
            <div class="section-head">
                <h2>Fee Details</h2>
                <a class="btn secondary" href="<%=ctx%>/user/fees">Open fees</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Course</th><th>Amount</th><th>Due</th><th>Status</th></tr></thead>
                    <tbody>
                    <% if (myFees != null && !myFees.isEmpty()) {
                        for (Map<String, Object> fee : myFees) { %>
                        <tr>
                            <td><strong><%=fee.get("courseName")%></strong><br><span class="muted"><%=fee.get("notes") == null ? "" : fee.get("notes")%></span></td>
                            <td>Rs. <%=fee.get("amount")%></td>
                            <td><%=fee.get("dueDate")%></td>
                            <td><span class="pill status-<%=fee.get("status")%>"><%=fee.get("status")%></span></td>
                        </tr>
                    <%  }
                    } else { %>
                        <tr><td colspan="4">No fee records yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </section>
    </div>
    <br>
    <section class="panel">
        <h2>Available Courses</h2>
        <div class="grid">
            <% if (courses != null && !courses.isEmpty()) {
                for (Course course : courses) {
                    boolean enrolled = false;
                    if (myCourses != null) {
                        for (Course mine : myCourses) {
                            if (mine.getCourseId() == course.getCourseId()) {
                                enrolled = true;
                                break;
                            }
                        }
                    }
            %>
                <div class="card">
                    <span class="pill"><%=course.getLevel()%></span>
                    <h3><%=course.getCourseName()%></h3>
                    <p class="muted"><%=course.getDescription()%></p>
                    <p><strong>Instructor:</strong> <%=course.getInstructorName()%></p>
                    <p><strong>Duration:</strong> <%=course.getDurationWeeks()%> weeks</p>
                    <p><strong>Fee:</strong> Rs. <%=course.getCourseFee()%></p>
                    <% if (enrolled) { %>
                        <button class="btn secondary" disabled>Already enrolled</button>
                    <% } else { %>
                        <form action="<%=ctx%>/user/enrollment" method="post">
                            <input type="hidden" name="courseId" value="<%=course.getCourseId()%>">
                            <input type="hidden" name="action" value="enroll">
                            <button class="btn" type="submit">Enroll</button>
                        </form>
                    <% } %>
                </div>
            <%  }
            } else { %>
                <div class="card"><h3>No courses available</h3></div>
            <% } %>
        </div>
    </section>
</main>
</body>
</html>
