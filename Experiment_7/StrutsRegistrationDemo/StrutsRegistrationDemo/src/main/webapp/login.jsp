<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2>User Login</h2>

    <s:actionerror cssClass="actionError" />

    <s:form action="login" method="post">
        <s:textfield name="username" label="Username" />
        <s:password  name="password" label="Password" />
        <s:submit value="Login" />
    </s:form>

    <p><a href="registerForm">New user? Register</a> | <a href="index.jsp">Home</a></p>
</div>
</body>
</html>
