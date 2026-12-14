<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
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
    <p>${requestScope.message}</p>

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
