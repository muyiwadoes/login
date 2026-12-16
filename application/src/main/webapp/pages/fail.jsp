<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Request Failed</title>
</head>
<body>
    <main>
        <h1>Request could not be completed</h1>
        <p>Please check your details and try again.</p>
        <p><a href="${pageContext.request.contextPath}/login">Return to login</a></p>
    </main>
</body>
</html>
