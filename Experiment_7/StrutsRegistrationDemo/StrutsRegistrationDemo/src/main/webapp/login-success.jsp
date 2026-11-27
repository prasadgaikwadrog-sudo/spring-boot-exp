<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login Successful</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2 class="success">Login Successful</h2>
    <!-- #session.USER reads the value stored by LoginAction: session.put("USER", username) -->
    <p>Welcome, <b><s:property value="#session.USER" /></b>!</p>
    <p><a href="index.jsp">Home</a></p>
</div>
</body>
</html>
