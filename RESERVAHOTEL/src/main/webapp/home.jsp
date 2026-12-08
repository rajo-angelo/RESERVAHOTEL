<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head><meta charset="UTF-8"><title>HOME</title></head>
<body>
    <p>Connecté : <c:out value="${sessionScope.utilisateurEmail}" /></p>
    <a href="${pageContext.request.contextPath}/utilisateur/profil">Profil</a>
    <form action="${pageContext.request.contextPath}/utilisateur/logout" method="post">
	    <button type="submit">Se déconnecter</button>
    </form>
</body>
</html>