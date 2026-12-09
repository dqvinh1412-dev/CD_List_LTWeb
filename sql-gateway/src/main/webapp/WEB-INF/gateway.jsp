<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>SQL Gateway</title>
</head>
<body>
<h1>The SQL Gateway</h1>
<form action="<c:url value='/gateway'/>" method="post">
    <label for="sql">SQL statement</label><br>
    <textarea id="sql" name="sql" rows="6" cols="72" required><c:out value="${sql}"/></textarea><br>
    <button type="submit">Execute</button>
</form>

<h2>SQL result</h2>
<c:choose>
    <c:when test="${not empty error}">
        <p role="alert"><c:out value="${error}"/></p>
    </c:when>
    <c:when test="${result.query}">
        <table>
            <thead>
            <tr>
                <c:forEach var="column" items="${result.columns}">
                    <th scope="col"><c:out value="${column}"/></th>
                </c:forEach>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="row" items="${result.rows}">
                <tr>
                    <c:forEach var="value" items="${row}">
                        <td><c:out value="${value}" default="NULL"/></td>
                    </c:forEach>
                </tr>
            </c:forEach>
            </tbody>
        </table>
        <p>Rows shown (up to 100): <c:out value="${result.rows.size()}"/></p>
    </c:when>
    <c:when test="${not empty result}">
        <p>Rows affected: <c:out value="${result.affectedRows}"/></p>
    </c:when>
</c:choose>
</body>
</html>
