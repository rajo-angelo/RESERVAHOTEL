<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Connexion" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <div class="form-card">
    <h1>Connexion</h1>
    <c:if test="${not empty param.inscrit}"><div class="alert alert-ok">Compte créé. Vous pouvez vous connecter.</div></c:if>
    <c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
    <form action="${ctx}/login" method="post">
   		<input name="action" value="login" type="hidden">
      <div class="field"><label for="email">Email</label>
        <input id="email" type="email" name="email" value="<c:out value='${email}'/>" autocomplete="email" required></div>
      <div class="field"><label for="mdp">Mot de passe</label>
        <input id="mdp" type="password" name="motdepasse" autocomplete="current-password" required></div>
      <button class="btn btn-primary" type="submit" style="width:100%">Se connecter</button>
    </form>
    <p class="mt small"> <a href="${ctx}/login?action=oublier">Mot de passe oublier</a></p>
    <p class="mt small">Pas encore de compte ? <a href="${ctx}/inscription">Créer un compte</a></p>
    
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>