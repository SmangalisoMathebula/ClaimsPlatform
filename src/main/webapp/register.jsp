<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Register - Claims Platform</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 380px; margin: 60px auto; }
        input { width: 100%; padding: 8px; margin: 6px 0 14px; box-sizing: border-box; }
        button { padding: 10px 18px; }
        .error { color: #b00020; }
        .success { color: #1b7f3b; }
    </style>
</head>
<body>
    <h2>Create an account</h2>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${param.success == '1'}">
        <p class="success">Account created. The login page comes next.</p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/register">
        <label>Full name</label>
        <input type="text" name="fullName" required>

        <label>Email</label>
        <input type="email" name="email" required>

        <label>Password (8+ characters)</label>
        <input type="password" name="password" required>

        <label>Confirm password</label>
        <input type="password" name="confirm" required>

        <button type="submit">Register</button>
    </form>
</body>
</html>