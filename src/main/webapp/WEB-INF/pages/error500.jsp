<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<% String ctx = request.getContextPath(); %>
<!DOCTYPE html>
<html>
<head>
    <title>Server Error | Music Academy</title>
    <link rel="stylesheet" href="<%=ctx%>/css/style.css">
</head>
<body>
<div class="topbar">
    <div class="brand">Music Academy</div>
    <div class="nav"><a href="<%=ctx%>/login">Login</a></div>
</div>
<main class="auth-wrap">
    <div class="auth-box">
        <h1>Something went wrong</h1>
        <p class="muted">Please check the database connection and Tomcat logs.</p>
        <a class="btn" href="<%=ctx%>/login">Go to login</a>
    </div>
</main>
</body>
</html>
