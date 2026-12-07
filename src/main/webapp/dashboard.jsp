<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<c:if test="${empty sessionScope.user}">
    <c:redirect url="/login"/>
</c:if>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Dashboard - Claims Platform</title>
    <style>
        body { font-family: Arial, sans-serif; max-width: 900px; margin: 60px auto; }
        .tag { background: #e8eefc; padding: 3px 10px; border-radius: 10px; font-size: 0.85em; }
        table { width: 100%; border-collapse: collapse; margin: 12px 0 24px; }
        th, td { text-align: left; padding: 8px 10px; border-bottom: 1px solid #ddd; }
        th { background: #f4f4f4; }
        .error { color: #b00020; }
        .success { color: #1b7f3b; }
        .button-link { display: inline-block; padding: 8px 14px; background: #1f4fd8; color: #fff; text-decoration: none; border-radius: 4px; }
    </style>
</head>
<body>
    <h2>Welcome, <c:out value="${sessionScope.user.fullName}"/></h2>
    <p>Signed in as <span class="tag"><c:out value="${sessionScope.user.role}"/></span></p>

    <c:if test="${not empty error}">
        <p class="error"><c:out value="${error}"/></p>
    </c:if>
    <c:if test="${not empty param.submitted}">
        <p class="success">Claim <strong><c:out value="${param.submitted}"/></strong> submitted successfully.</p>
    </c:if>

    <c:if test="${sessionScope.user.role == 'CUSTOMER'}">
        <h3>Your policies</h3>
        <c:choose>
            <c:when test="${empty policies}">
                <p>You have no policies yet.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <tr>
                        <th>Policy</th><th>Type</th><th>Cover (R)</th>
                        <th>Excess (R)</th><th>Period</th><th>Status</th>
                    </tr>
                    <c:forEach var="p" items="${policies}">
                        <tr>
                            <td><c:out value="${p.policyNumber}"/></td>
                            <td><c:out value="${p.policyType}"/></td>
                            <td><c:out value="${p.coverAmount}"/></td>
                            <td><c:out value="${p.excess}"/></td>
                            <td><c:out value="${p.startDate}"/> to <c:out value="${p.endDate}"/></td>
                            <td><c:out value="${p.status}"/></td>
                        </tr>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>

        <h3>Your claims</h3>
        <p><a class="button-link" href="${pageContext.request.contextPath}/claims/new">File a new claim</a></p>
        <c:choose>
            <c:when test="${empty claims}">
                <p>You have not filed any claims yet.</p>
            </c:when>
            <c:otherwise>
                <table>
                    <tr>
                        <th>Claim</th><th>Policy</th><th>Incident date</th>
                        <th>Amount (R)</th><th>Status</th><th>Filed</th>
                    </tr>
                    <c:forEach var="cl" items="${claims}">
                        <tr>
                            <td><c:out value="${cl.claimNumber}"/></td>
                            <td><c:out value="${cl.policyNumber}"/></td>
                            <td><c:out value="${cl.incidentDate}"/></td>
                            <td><c:out value="${cl.amountClaimed}"/></td>
                            <td><c:out value="${cl.status}"/></td>
                            <td><c:out value="${cl.createdAt}"/></td>
                        </tr>
                    </c:forEach>
                </table>
            </c:otherwise>
        </c:choose>
    </c:if>

        <c:if test="${sessionScope.user.role == 'ADMIN'}">
        <p><a class="button-link" href="${pageContext.request.contextPath}/admin/claims">Review new claims</a></p>
    </c:if>
       <c:if test="${sessionScope.user.role == 'ASSESSOR'}">
        <p><a class="button-link" href="${pageContext.request.contextPath}/assessor/claims">My assigned claims</a></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/logout">
        <button type="submit">Log out</button>
    </form>
</body>
</html>