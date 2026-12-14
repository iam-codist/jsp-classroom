<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%-- AuthServlet forwards GET /login here. The servlet creates the session after a successful POST. --%>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Log in</title>
</head>
<body>
<main>
    <h1>Log in</h1>
    <%-- The servlet sets message on the current request when there is feedback to display. --%>
    <p>${requestScope.message}</p>

    <%-- contextPath keeps the form URL correct under the app's folder in Tomcat.
         The name attributes become the parameter keys in AuthServlet.login. --%>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <p><label>Username <input name="username" autocomplete="username" maxlength="20" required></label></p>
        <p><label>Password <input name="password" type="password" autocomplete="current-password"
                                  maxlength="128" required></label></p>
        <button type="submit">Log in</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/register">Create an account</a></p>
</main>
</body>
</html>
