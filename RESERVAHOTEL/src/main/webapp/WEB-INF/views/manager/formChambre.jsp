<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Chambre" scope="request"/>
<c:set var="activeMenu" value="rooms" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/manager-sidebar.jspf" %>
<h1>${ empty chambre || chambre.getId()==0  ? 'Ajouter une chambre' : 'Modifier la chambre'}</h1>
<c:if test="${not empty message}"><div class="alert alert-error" role="alert"><c:out value="${message}"/></div></c:if>
<div class="form-card wide" style="margin:0">
  <form action="${ctx}/manager/chambre/enregistrer" method="post">
    <c:if test="${not empty chambre}"><input type="hidden" name="id" value="${chambre.getId()}"></c:if>
    <div class="two">
      <div class="field"><label for="nom">Nom ou numéro</label><input id="nom" name="nom" value="<c:out value='${chambre.getNom()}'/>" maxlength="100" required></div>
      <div class="field"><label for="type">Type</label>
        <input id="type" name="type" list="types" value="<c:out value='${chambre.getType()}'/>" maxlength="50" placeholder="Simple, Double, Suite...">
        <datalist id="types"><option>Simple</option><option>Double</option><option>Twin</option><option>Familiale</option><option>Suite</option></datalist></div>
    </div>
    <div class="two">
      <div class="field"><label for="prix">Prix par nuit (Ar)</label><input id="prix" type="number" name="prix" min="0" step="1000" value="${chambre.getPrix()}" required></div>
      <div class="field"><label for="cap">Capacité (personnes)</label><input id="cap" type="number" name="capacite" min="1" max="20" value="${empty chambre ? 2 : chambre.getCapacite()}" required></div>
    </div>
    <div class="field"><label for="desc">Description</label><textarea id="desc" name="description"><c:out value="${chambre.getDescription()}"/></textarea></div>
    <label class="checkline"><input type="checkbox" name="active" value="true" ${  chambre.getStatut() == "disponible" ? 'checked' : ''}> Chambre disponible à la réservation</label>
    <div class="btn-row">
      <button class="btn btn-primary" type="submit">Enregistrer</button>
      <a class="btn btn-outline" href="${ctx}/manager/chambre/liste">Annuler</a>
    </div>
  </form>
</div>
</section></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>