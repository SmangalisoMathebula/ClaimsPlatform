<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<c:if test="${empty sessionScope.user}">
    <c:redirect url="/login"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>New claim - Claims Platform</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 460px; margin: 60px auto; }
        input, select, textarea { width: 100%; padding: 8px; margin: 6px 0 14px; box-sizing: border-box; font-family: inherit; }
        button { padding: 10px 18px; }
        .error { color: #b00020; }
    </style>
</head>
<body>
    <h2>File a new claim</h2>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/claims/new">
        <label>Policy</label>
        <select name="policyId" required>
            <option value="">Choose a policy</option>
            <c:forEach var="p" items="${policies}">
                <c:if test="${p.status == 'ACTIVE'}">
                    <option value="${p.id}" ${param.policyId == p.id ? 'selected' : ''}>
                        <c:out value="${p.policyNumber}"/> - <c:out value="${p.policyType}"/>
                        (cover R<c:out value="${p.coverAmount}"/>)
                    </option>
                </c:if>
            </c:forEach>
        </select>

        <label>Date of incident</label>
        <input type="date" name="incidentDate" value="<c:out value='${param.incidentDate}'/>" required>

        <label>Amount you are claiming (R)</label>
        <input type="number" name="amount" step="0.01" min="0.01" value="<c:out value='${param.amount}'/>" required>

        <label>What happened?</label>
        <textarea name="description" rows="4" required><c:out value="${param.description}"/></textarea>

        <button type="submit">Submit claim</button>
        <a href="${pageContext.request.contextPath}/dashboard">Cancel</a>
    </form>
</body>
</html>