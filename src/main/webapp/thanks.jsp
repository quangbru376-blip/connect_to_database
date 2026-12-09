<%--
  Created by IntelliJ IDEA.
  User: asus
  Date: 12/9/2026
  Time: 8:41 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>The SQLGateway</title>
    <link rel="stylesheet" href="style.css" type="text/css">
</head>
<body>
    <h1>Thanks for joining us</h1>
    <p><b>Your information: </b></p>
    <br>
    <p><b>Email:</b> ${user.email}</p><br>
    <p><b>First name:</b> ${user.firstName}</p><br>
    <p><b>Last name:</b> ${user.lastName}</p><br>

<form action="emailList" method="post">
    <input type="hidden" name="action" value="join">
    <input type="submit" value="Back">
</form>
</body>
</html>
