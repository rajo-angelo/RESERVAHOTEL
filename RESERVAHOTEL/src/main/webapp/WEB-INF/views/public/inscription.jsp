<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>inscription</title>
</head>
<body>
	<p> <c:out value="${ message }"></c:out> </p>
	<form action="${pageContext.request.contextPath}/utilisateur/inscription" method="post">
	<label for="nom">Nom</label>
	<input name="nom" id="nom" value='<c:out value="${utilisateur.getNom() }"></c:out>'><br>
	<label for="email">Email</label>
	<input name="email" id="email" value='<c:out value="${utilisateur.getEmail() }"></c:out>'><br>
	<label for="motdepasse">Mot de passe</label>
	<input name="motdepasse" id="motdepasse"><br>
	<label for="confirme">Confirmation mot de passe</label>
	<input name="confirme" id="confirme" ><br>
	<button>Inscrire</button>
	</form>
</body>
</html>