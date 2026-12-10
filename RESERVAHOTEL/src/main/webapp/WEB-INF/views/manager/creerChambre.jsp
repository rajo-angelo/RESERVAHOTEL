<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>chambre - creation</title>
</head>
<body>
	<p> <c:out value="${ message }"></c:out> </p>
	<form action="${pageContext.request.contextPath}/manager/chambre/creer" method="post">
	<label for="nom">Nom</label>
	<input name="nom" id="nom" value='<c:out value="${chambre.getNom() }"></c:out>'><br>
	<label for="type">Type</label>
	<input name="type" id="type" value='<c:out value="${chambre.getType() }"></c:out>'><br>
	<label for="capacite">Capacite </label>
	<input name="capacite" id="capacite" value='<c:out value="${chambre.getCapacite() }"></c:out>'><br>
	<label for="prix">Prix par heurs </label>
	<input name="prix" id="prix" value='<c:out value="${chambre.getPrix() }"></c:out>'><br>
	<label for="description">Description </label>
	<textarea id="description" name="description" rows="5" cols="40" placeholder="Écrivez ici..."><c:out value="${chambre.getDescription() }"></c:out></textarea>

	<button>Creer</button>
	</form>
</body>
</html>