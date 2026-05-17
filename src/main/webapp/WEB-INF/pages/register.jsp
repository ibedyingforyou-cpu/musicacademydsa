<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% String ctx = request.getContextPath(); %>
<!DOCTYPE html>
<html>
<head>
    <title>Register | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar">
    <div class="brand">Music Academy</div>
    <div class="nav">
        <a href="<%=ctx%>/login">Login</a>
    </div>
</div>
<main class="auth-wrap">
    <div class="auth-box">
        <h1>Create student account</h1>
        <p class="muted">Join classes, track enrolled courses, and manage your academy profile.</p>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert error"><%=request.getAttribute("error")%></div>
        <% } %>
        <form class="form-grid" action="<%=ctx%>/register" method="post">
            <div class="form-grid two">
                <label>First name <input type="text" name="firstName" required></label>
                <label>Last name <input type="text" name="lastName" required></label>
            </div>
            <div class="form-grid two">
                <label>Username <input type="text" name="username" required></label>
                <label>Email <input type="email" name="email" required></label>
            </div>
            <div class="form-grid two">
                <label>Password <input type="password" name="password" required></label>
                <label>Confirm password <input type="password" name="confirmPassword" required></label>
            </div>
            <div class="form-grid two">
                <label>Phone <input type="text" name="phone" required></label>
                <label>City <input type="text" name="city" required></label>
            </div>
            <button class="btn" type="submit">Register</button>
        </form>
    </div>
</main>
</body>
</html>
