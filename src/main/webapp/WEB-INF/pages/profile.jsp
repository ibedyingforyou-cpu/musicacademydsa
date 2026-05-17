<%@ page import="com.musicacademy.model.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    User profile = (User) request.getAttribute("profile");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Profile | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar glass">
    <div class="brand">Music Academy</div>
    <div class="nav">
        <a href="<%=ctx%>/<%="admin".equals(session.getAttribute("role")) ? "admin" : "user"%>/dashboard">Dashboard</a>
        <a href="<%=ctx%>/profile">Profile</a>
        <a href="<%=ctx%>/logout">Logout</a>
    </div>
</div>
<main class="page">
    <div class="section-head">
        <div>
            <span class="eyebrow">Account</span>
            <h2>Profile Settings</h2>
            <p class="muted">Keep your contact information and password up to date.</p>
        </div>
    </div>
    <% if (session.getAttribute("success") != null) { %>
        <div class="alert success"><%=session.getAttribute("success")%></div>
        <% session.removeAttribute("success"); %>
    <% } %>
    <% if (session.getAttribute("error") != null) { %>
        <div class="alert error"><%=session.getAttribute("error")%></div>
        <% session.removeAttribute("error"); %>
    <% } %>
    <div class="split">
        <section class="panel">
            <h2>Personal details</h2>
            <form class="form-grid" action="<%=ctx%>/profile" method="post">
                <input type="hidden" name="action" value="profile">
                <div class="form-grid two">
                    <label>First name <input name="firstName" value="<%=profile.getFirstName()%>" required></label>
                    <label>Last name <input name="lastName" value="<%=profile.getLastName()%>" required></label>
                </div>
                <label>Email <input type="email" name="email" value="<%=profile.getEmail()%>" required></label>
                <div class="form-grid two">
                    <label>Phone <input name="phone" value="<%=profile.getPhone() == null ? "" : profile.getPhone()%>"></label>
                    <label>City <input name="city" value="<%=profile.getCity() == null ? "" : profile.getCity()%>"></label>
                </div>
                <label>Address <textarea name="address"><%=profile.getAddress() == null ? "" : profile.getAddress()%></textarea></label>
                <button class="btn" type="submit">Save profile</button>
            </form>
        </section>
        <section class="panel accent-panel">
            <h2>Password</h2>
            <p class="muted">Use at least 6 characters.</p>
            <form class="form-grid" action="<%=ctx%>/profile" method="post">
                <input type="hidden" name="action" value="password">
                <label>New password <input type="password" name="newPassword" required></label>
                <button class="btn secondary" type="submit">Change password</button>
            </form>
        </section>
    </div>
</main>
</body>
</html>
