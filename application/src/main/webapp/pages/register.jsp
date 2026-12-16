<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Register</title>
</head>
<body>
    <main>
        <h1>Create an account</h1>
        <p>${errorMessage}</p>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">

            <label for="firstName">First name</label>
            <input id="firstName" type="text" name="firstName" maxlength="250" required>

            <label for="lastName">Last name</label>
            <input id="lastName" type="text" name="lastName" maxlength="250" required>

            <label for="email">Email</label>
            <input id="email" type="email" name="email" maxlength="250"
                   autocomplete="email" required>

            <label for="userName">Username</label>
            <input id="userName" type="text" name="userName" maxlength="250"
                   autocomplete="username" required>

            <label for="password">Password</label>
            <input id="password" type="password" name="password"
                   autocomplete="new-password" minlength="12" required>

            <button type="submit">Register</button>
            <button type="reset">Reset</button>
        </form>

        <p>Already registered?
            <a href="${pageContext.request.contextPath}/login">Login here</a>
        </p>
    </main>
</body>
</html>
