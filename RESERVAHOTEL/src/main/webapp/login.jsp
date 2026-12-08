<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>login</title>
</head>
<body>
	<p> <c:out value="${ message }"></c:out> </p>
	<form action="${pageContext.request.contextPath}/utilisateur/login" method="post">
	<label for="email">Email</label>
	<input name="email" id="email" value='<c:out value="${email }"></c:out>'><br>
	<label for="motdepasse">Mot de passe</label>
	<input name="motdepasse" id="motdepasse"><br>
	<button>Login</button>
	</form>
</body>
</html>