<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2>User Registration</h2>

    <!-- Errors added with addActionError() (e.g. duplicate username) -->
    <s:actionerror cssClass="actionError" />

    <!-- s:form sends the data to the "register" action.
         Field errors (addFieldError) are shown automatically above each field. -->
    <s:form action="register" method="post">
        <s:textfield name="username" label="Username" />
        <s:textfield name="email"    label="Email" />
        <s:password  name="password" label="Password" />
        <s:textfield name="dob"      label="DOB (dd-MM-yyyy)" />
        <s:submit value="Register" />
    </s:form>

    <p><a href="loginForm">Already registered? Login</a> | <a href="index.jsp">Home</a></p>
</div>
</body>
</html>
