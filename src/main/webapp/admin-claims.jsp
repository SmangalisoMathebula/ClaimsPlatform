<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<c:if test="${empty sessionScope.user}">
    <c:redirect url="/login"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Claims queue - Claims Platform</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 1000px; margin: 60px auto; }
        table { width: 100%; border-collapse: collapse; margin: 12px 0 24px; }
        th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #ddd; vertical-align: top; }
        th { background: #f4f4f4; }
        .error { color: #b00020; }
        .success { color: #1b7f3b; }
        select { padding: 6px; }
        button { padding: 6px 12px; }
    </style>
</head>
<body>
    <h2>New claims waiting for an assessor</h2>
    <p><a href="${pageContext.request.contextPath}/dashboard">Back to dashboard</a></p>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${param.assigned == '1'}">
        <p class="success">Claim assigned.</p>
    </c:if>

    <c:choose>
        <c:when test="${empty claims}">
            <p>There are no unassigned claims right now.</p>
        </c:when>
        <c:otherwise>
            <c:if test="${empty assessors}">
                <p class="error">There are no assessors yet, so claims cannot be assigned.</p>
            </c:if>
            <table>
                <tr>
                    <th>Claim</th><th>Customer</th><th>Policy</th><th>Incident</th>
                    <th>Amount (R)</th><th>Description</th><th>Assign to</th>
                </tr>
                <c:forEach var="cl" items="${claims}">
                    <tr>
                        <td><c:out value="${cl.claimNumber}"/></td>
                        <td><c:out value="${cl.customerName}"/></td>
                        <td><c:out value="${cl.policyNumber}"/></td>
                        <td><c:out value="${cl.incidentDate}"/></td>
                        <td><c:out value="${cl.amountClaimed}"/></td>
                        <td><c:out value="${cl.description}"/></td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/claims">
                                <input type="hidden" name="claimId" value="${cl.id}">
                                <select name="assessorId" required>
                                    <option value="">Choose assessor</option>
                                    <c:forEach var="a" items="${assessors}">
                                        <option value="${a.id}"><c:out value="${a.fullName}"/></option>
                                    </c:forEach>
                                </select>
                                <button type="submit">Assign</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</body>
</html>