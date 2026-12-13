<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Mon profil" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <h1>Mon profil</h1>
  <c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
  <c:if test="${not empty succes}"><div class="alert alert-ok" role="status"><c:out value="${succes}"/></div></c:if>
  <div class="two">
    <div class="form-card" style="max-width:none;width:100%">
      <h2>Mes informations</h2>
      <form action="${ctx}/utilisateur/modifier" method="post">
        <div class="field"><label for="nom">Nom</label><input id="nom" name="nom" value="<c:out value='${sessionScope.utilisateur.getNom()}'/>" maxlength="100" required></div>
        <div class="field"><label for="email">Email</label><input id="email" type="email" name="email" value="<c:out value='${sessionScope.utilisateur.getEmail()}'/>" maxlength="150" required></div>
        <p class="muted small">Rôle : <c:out value="${sessionScope.utilisateur.getRole()}"/></p>
        <button class="btn btn-primary" type="submit">Enregistrer</button>
      </form>
    </div>
    <div class="form-card" style="max-width:none;width:100%">
      <h2>Changer le mot de passe</h2>
      <form action="${ctx}/utilisateur/modifier/motdepasse" method="post" data-match>
        <div class="field"><label for="ancien">Mot de passe actuel</label><input id="ancien" type="password" name="ancien_mot_de_passe" autocomplete="current-password" required></div>
        <div class="field"><label for="nouveau">Nouveau mot de passe</label><input id="nouveau" type="password" name="nouveau_mot_de_passe" minlength="6" autocomplete="new-password" required></div>
        <div class="field"><label for="conf">Confirmer</label><input id="conf" type="password" name="confirmation" minlength="6" autocomplete="new-password" required></div>
        <button class="btn btn-primary" type="submit">Changer le mot de passe</button>
      </form>
    </div>
  </div>
  <c:if test="${sessionScope.utilisateur.getRole() == 'client'}"><p class="mt"><a href="${ctx}/my-bookings">Voir mes réservations</a></p></c:if>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>