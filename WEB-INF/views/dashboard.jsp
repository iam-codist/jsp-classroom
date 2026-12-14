<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dashboard</title>
</head>
<body>
<main>
    <h1>Dashboard</h1>
    <p>Welcome, ${requestScope.username}.</p>

    <% if (request.getAttribute("studentNumber") != null) { %>
    <h2>Student details</h2>
    <dl>
        <dt>Student number</dt>
        <dd>${requestScope.studentNumber}</dd>
        <dt>Name</dt>
        <dd>${requestScope.studentName}</dd>
        <dt>Programme</dt>
        <dd>${requestScope.programme}</dd>
        <dt>Semester</dt>
        <dd>${requestScope.semester}</dd>
        <dt>CGPA</dt>
        <dd>${requestScope.cgpa} / 10</dd>
        <dt>Attendance</dt>
        <dd>${requestScope.attendance}</dd>
    </dl>
    <% } else { %>
    <p>Student details haven’t been added for this account.</p>
    <% } %>

    <form method="post" action="${pageContext.request.contextPath}/logout">
        <button type="submit">Log out</button>
    </form>
</main>
</body>
</html>
