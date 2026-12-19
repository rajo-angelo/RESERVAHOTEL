<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Connexion" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <div class="form-card">
    <h1>Changement de mot de passe</h1>
        <p>
        Un code à 6 chiffres a été envoyé à
        <strong><c:out value="${emailMasque}"/></strong>.
        Il est valable 10 minutes.
    </p>
    <c:if test="${not empty info}"><div class="alert alert-ok"> <c:out value="${info }"></c:out> </div></c:if>
    <c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
    <form action="${ctx}/verification" method="post">
    	<input type="hidden" name="action" value="oublier">
      <div class="field"><label for="email">Code</label>
         <input type="text" name="code" inputmode="numeric" pattern="[0-9]{6}"
               maxlength="6" autocomplete="one-time-code" required autofocus></div>
        <div class="field"><label for="motdepasse">Nouveau mot de passe </label>
        <input id="motdepasse" type="password" name="nouveamotdepasse"  autocomplete="new-password" required></div>
      <div class="field"><label for="conf">Confirmer le mot de passe</label>
        <input id="confirme" type="password" name="confirme"  autocomplete="new-password" required></div>
      <button class="btn btn-primary" type="submit" style="width:100%">Verifier</button>
    </form>
     <form action="${pageContext.request.contextPath}/verification" method="post">
        <input type="hidden" name="action" value="renvoyer">
        <button type="submit">Renvoyer le code</button>
    </form>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
