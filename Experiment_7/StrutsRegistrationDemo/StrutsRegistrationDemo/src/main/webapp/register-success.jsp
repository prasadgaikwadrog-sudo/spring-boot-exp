<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Registered</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2 class="success">Registration Successful</h2>
    <!-- s:property calls getUsername() / getEmail() on the action -->
    <p>User <b><s:property value="username" /></b> (<s:property value="email" />) has been saved in the database.</p>
    <p>You may <a href="loginForm">login</a> now.</p>
</div>
</body>
</html>
