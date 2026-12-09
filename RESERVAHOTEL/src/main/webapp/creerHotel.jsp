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
	<form action="${pageContext.request.contextPath}/hotel/creer" method="post">
	<label for="nom">Nom</label>
	<input name="nom" id="nom" value='<c:out value="${hotel.getNom() }"></c:out>'><br>
	<label for="ville">Ville</label>
	<input name="ville" id="ville" value='<c:out value="${hotel.getVille() }"></c:out>'><br>
	<label for="adresse">Adresse </label>
	<input name="adresse" id="adresse" value='<c:out value="${hotel.getAdresse() }"></c:out>'><br>
	<label for="desrciption">Adresse </label>
	<textarea id="desrciption" name="desrciption" rows="5" cols="40" placeholder="Écrivez ici..."><c:out value="${hotel.getDescription() }"></c:out></textarea>

	<button>Creer</button>
	</form>
</body>
</html>