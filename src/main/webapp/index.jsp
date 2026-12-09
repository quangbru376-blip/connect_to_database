<%--
  Created by IntelliJ IDEA.
  User: asus
  Date: 12/9/2026
  Time: 4:01 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib prefix="c" uri="jakarta.tags.core"%>

<html>
<head>
    <meta charset="UTF-8">
    <title>The SQL Gateway</title>
    <link rel="stylesheet" href="style.css" type="text/css">
</head>
<body>
        <c:if  test="${sqlStatement == null}">
            <c:set var="sqlStatement" value="Select * from users"/>
        </c:if>
    <h1>Join our EmailList</h1>
    <p>To join our EmailList, enter your name and email address below</p>
    ${message}

    <form action="emailList" method="post">
        <input type="hidden" name="action" value="add">
        <label><b>Email:</b></label>
        <input type="email" name="inputEmail" required><br>

        <label><b>First name:</b></label>
        <input type="text" name="inputFirstName" required><br>

        <label><b>Last name:</b></label>
        <input type="text" name="inputLastName" required><br>

        <input type="submit" value="Join now">
    </form>
</body>
</html>
