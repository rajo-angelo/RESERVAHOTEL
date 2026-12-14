<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Devenir partenaire" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <div class="form-card">
    <h1>Devenir partenaire</h1>
    <p class="muted">Créez votre compte de gestionnaire. Vous pourrez ensuite ajouter votre hôtel et vos chambres. L'hôtel est publié après validation par l'administrateur.</p>
    <c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
    <form action="${ctx}/partenaire/inscription" method="post" data-match>
    	<input type="hidden" name="role" value="manager">
      <div class="field"><label for="nom">Votre nom</label>
        <input id="nom" name="nom" value="<c:out value='${utilisateur.getNom()}'/>" maxlength="100" autocomplete="name" required></div>
      <div class="field"><label for="email">Email</label>
        <input id="email" type="email" name="email" value="<c:out value='${utilisateur.getEmail() }'/>" maxlength="150" autocomplete="email" required></div>
      <div class="field"><label for="mdp">Mot de passe (6 caractères minimum)</label>
        <input id="mdp" type="password" name="motdepasse" minlength="6" autocomplete="new-password" required></div>
      <div class="field"><label for="conf">Confirmer le mot de passe</label>
        <input id="conf" type="password" name="confirmation" minlength="6" autocomplete="new-password" required></div>
      <button class="btn btn-primary" type="submit" style="width:100%">Créer mon compte partenaire</button>
    </form>
    <p class="mt small">Vous voulez seulement réserver ? <a href="${ctx}/inscription">Créer un compte client</a></p>
    <p class="small">Déjà inscrit ? <a href="${ctx}/login">Se connecter</a></p>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>