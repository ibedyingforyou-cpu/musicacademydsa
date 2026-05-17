<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% String ctx = request.getContextPath(); %>
<!DOCTYPE html>
<html>
<head>
    <title>Login | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar">
    <div class="brand">Music Academy</div>
    <div class="nav">
        <a href="<%=ctx%>/register">Register</a>
    </div>
</div>
<main class="auth-wrap">
    <div class="auth-box">
        <h1>Welcome back</h1>
        <p class="muted">Login to continue to your academy dashboard.</p>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert error"><%=request.getAttribute("error")%></div>
        <% } %>
        <% if (request.getAttribute("success") != null) { %>
            <div class="alert success"><%=request.getAttribute("success")%></div>
        <% } %>
        <form class="form-grid" action="<%=ctx%>/login" method="post">
            <label>Username
                <input type="text" name="username" required>
            </label>
            <label>Password
                <input type="password" name="password" required>
            </label>
            <button class="btn" type="submit">Login</button>
        </form>
        <p class="muted">New student? <a href="<%=ctx%>/register">Create an account</a></p>
    </div>
</main>
</body>
</html>
