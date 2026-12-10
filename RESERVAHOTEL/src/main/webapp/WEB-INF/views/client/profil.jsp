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
	<p>Nom : <c:out value="${utilisateur.getNom() }"></c:out></p>
	<p>Id : <c:out value="${utilisateur.getId() }"></c:out></p>
	<p>Email : <c:out value="${utilisateur.getEmail() }"></c:out></p>
	<p>Role : <c:out value="${utilisateur.getRole() }"></c:out></p>
	
	<c:if test="${utilisateur.getRole().equals('client') }">
		<a href="${pageContext.request.contextPath}/hotel/creer">Creer mon hotel</a>
	</c:if>
	<c:if test="${utilisateur.getRole().equals('manager') }">
		<a href="${pageContext.request.contextPath}/manager/hotel/creer">Consulter mon hotel</a>
		<a href="${pageContext.request.contextPath}/manager/chambre/creer">Ajouter un chambre</a>
		<a href="${pageContext.request.contextPath}/manager/chambre/liste">Voir listen chambre</a>
	</c:if>
	
</body>
</html>