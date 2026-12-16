<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login</title>
</head>
<body>
    <main>
        <h1>Login</h1>
        <p>${errorMessage}</p>
        <p>${successMessage}</p>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">

            <label for="userName">Username</label>
            <input id="userName" type="text" name="userName"
                   autocomplete="username" required>

            <label for="password">Password</label>
            <input id="password" type="password" name="password"
                   autocomplete="current-password" required>

            <button type="submit">Login</button>
            <button type="reset">Reset</button>
        </form>

        <p>New user? <a href="${pageContext.request.contextPath}/register">Register here</a></p>
    </main>
</body>
</html>
