<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login - Claims Platform</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 380px; margin: 60px auto; }
        input { width: 100%; padding: 8px; margin: 6px 0 14px; box-sizing: border-box; }
        button { padding: 10px 18px; }
        .error { color: #b00020; }
        .success { color: #1b7f3b; }
    </style>
</head>
<body>
    <h2>Log in</h2>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${param.registered == '1'}">
        <p class="success">Account created. Please log in.</p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <label>Email</label>
        <input type="email" name="email" required>

        <label>Password</label>
        <input type="password" name="password" required>

        <button type="submit">Log in</button>
    </form>

    <p>No account? <a href="${pageContext.request.contextPath}/register.jsp">Register</a></p>
</body>
</html>