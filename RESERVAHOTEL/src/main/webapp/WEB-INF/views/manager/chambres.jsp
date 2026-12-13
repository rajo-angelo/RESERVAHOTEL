<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Commande - liste </title>
</head>
<body>	
	<p><c:out value="${message }"></c:out> </p>
	<table border="1">
		<tr>
			<th>ID</th>
			<th>Numero/nom</th>
			<th>Type</th>
			<th>Description</th>
			<th>Capacite</th>
			<th>Prix(/heur)</th>
			<th>Action</th>
		</tr>
		<c:forEach var="c" items="${chambres}">
		<tr>
			<td><c:out value="${c.getId() }"></c:out> </td>
			<td><c:out value="${c.getNom() }"></c:out> </td>
			<td><c:out value="${c.getType() }"></c:out> </td>
			<td><c:out value="${c.getDescription() }"></c:out> </td>
			<td><c:out value="${c.getCapacite() }"></c:out> </td>
			<td><c:out value="${c.getPrix() }"></c:out> </td>

			<td>
				<a href="${pageContext.request.contextPath}/manager/chambre/detail/${c.getId()}">Detail</a>
				<a href="${pageContext.request.contextPath}/manager/chambre/supprimer/${c.getId()}">Supprimer</a>
			</td>
		</tr>
		
		</c:forEach>
	</table>
</body>
</html>	




		
		