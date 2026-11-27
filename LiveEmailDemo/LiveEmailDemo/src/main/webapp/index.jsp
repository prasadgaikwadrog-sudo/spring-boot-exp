<%@ taglib prefix="s" uri="/struts-tags" %>
<html>
<head><title>Email Validation</title></head>
<body>
    <h2>Email Validation Form</h2>
    <s:form action="validateEmail">
        <s:textfield name="email" label="Enter Email" />
        <s:submit value="Check" />
    </s:form>  
    <s:fielderror fieldName="email" /> 
</body>
</html>