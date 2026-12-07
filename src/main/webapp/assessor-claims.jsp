<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<c:if test="${empty sessionScope.user}">
    <c:redirect url="/login"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My claims - Claims Platform</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 1100px; margin: 60px auto; }
        table { width: 100%; border-collapse: collapse; margin: 12px 0 24px; }
        th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #ddd; vertical-align: top; }
        th { background: #f4f4f4; }
        .error { color: #b00020; }
        .success { color: #1b7f3b; }
        input[type=number], input[type=text] { padding: 6px; width: 100%; box-sizing: border-box; margin-bottom: 6px; }
        button { padding: 6px 12px; margin-right: 6px; }
    </style>
</head>
<body>
    <h2>Claims assigned to me</h2>
    <p><a href="${pageContext.request.contextPath}/dashboard">Back to dashboard</a></p>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${param.done == '1'}">
        <p class="success">Decision saved.</p>
    </c:if>

    <c:choose>
        <c:when test="${empty claims}">
            <p>You have no claims waiting for a decision.</p>
        </c:when>
        <c:otherwise>
            <table>
                <tr>
                    <th>Claim</th><th>Customer</th><th>Policy</th><th>Incident</th>
                    <th>Claimed (R)</th><th>Description</th><th>Decision</th>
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
                            <form method="post" action="${pageContext.request.contextPath}/assessor/claims">
                                <input type="hidden" name="claimId" value="${cl.id}">
                                <label>Approved amount (R)</label>
                                <input type="number" name="approvedAmount" step="0.01" min="0.01"
                                       value="<c:out value='${cl.amountClaimed}'/>">
                                <label>Note (required to reject)</label>
                                <input type="text" name="note" maxlength="500">
                                <button type="submit" name="action" value="approve">Approve</button>
                                <button type="submit" name="action" value="reject">Reject</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </table>
        </c:otherwise>
    </c:choose>
</body>
</html>