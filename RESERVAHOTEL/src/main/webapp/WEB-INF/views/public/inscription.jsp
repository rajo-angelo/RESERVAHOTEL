<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Créer un compte" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <div class="form-card">
    <h1>Créer un compte</h1>
    <p class="muted">Créez un compte pour réserver une chambre.</p>
    <c:if test="${not empty message}"><div class="alert alert-error" role="alert"><c:out value="${message}"/></div></c:if>
    <form action="${ctx}/inscription" method="post" data-match>
		<input type="hidden" name="role" value="client">
      <div class="field"><label for="nom">Nom complet</label>
        <input id="nom" name="nom" value="<c:out value='${utilisateur.getNom()}'/>" maxlength="100" autocomplete="name" required></div>
      <div class="field"><label for="email">Email</label>
        <input id="email" type="email" name="email" value="<c:out value='${utilisateur.getEmail() }'/>" maxlength="150" autocomplete="email" required></div>
      <div class="field"><label for="motdepasse">Mot de passe </label>
        <input id="motdepasse" type="password" name="motdepasse"  autocomplete="new-password" required></div>
      <div class="field"><label for="conf">Confirmer le mot de passe</label>
        <input id="confirme" type="password" name="confirme"  autocomplete="new-password" required></div>
      <button class="btn btn-primary" type="submit" style="width:100%">Créer mon compte</button>
    </form>
    <p class="mt small">Vous gérez un hôtel ? <a href="${ctx}/partenaire/inscription">Créer un compte partenaire</a></p>
    <p class="small">Déjà inscrit ? <a href="${ctx}/login">Se connecter</a></p>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>