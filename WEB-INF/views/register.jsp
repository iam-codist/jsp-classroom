<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Register</title>
</head>
<body>
<main>
    <h1>Register</h1>
    <p>${requestScope.message}</p>

    <form method="post" action="${pageContext.request.contextPath}/register">
        <p><label>Username <input name="username" autocomplete="username"
                                  pattern="[A-Za-z0-9_]{3,20}" maxlength="20"
                                  aria-describedby="username-help" required></label></p>
        <p id="username-help">Use 3 to 20 letters, digits, or underscores.</p>
        <p><label>Password <input name="password" type="password" autocomplete="new-password"
                                  minlength="8" maxlength="128"
                                  aria-describedby="password-help" required></label></p>
        <p id="password-help">Use 8 to 128 characters.</p>
        <button type="submit">Create account</button>
    </form>

    <p><a href="${pageContext.request.contextPath}/login">Log in</a></p>
</main>
</body>
</html>
