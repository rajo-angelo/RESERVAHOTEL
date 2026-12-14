<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Mon hôtel" scope="request"/>
<c:set var="activeMenu" value="hotel" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/manager-sidebar.jspf" %>
<h1>${empty hotel ? 'Créer mon hôtel' : 'Mon hôtel'}
  <c:if test="${not empty hotel}"><span class="badge badge-${hotel.getStatut()}"></span></c:if></h1>
<c:if test="${empty hotel}"><div class="alert alert-info">Renseignez les informations de votre hôtel. Il sera publié après validation.</div></c:if>
<c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
<div class="form-card wide" style="margin:0">
  <form action="${ctx}/manager/hotel/enregistrer" method="post">
  	 <c:if test="${not empty hotel}"><input  name="id" value="${hotel.getId()}"></c:if>
    <div class="field"><label for="nom">Nom de l'hôtel</label><input id="nom" name="nom" value="<c:out value='${hotel.getNom()}'/>" maxlength="150" required></div>
    <div class="two">
      <div class="field"><label for="ville">Ville</label><input id="ville" name="ville" value="<c:out value='${hotel.getVille()}'/>" maxlength="100" required></div>
    </div>
    <div class="field"><label for="adresse">Adresse</label><input id="adresse" name="adresse" value="<c:out value='${hotel.getAdresse()}'/>" maxlength="255"></div>
    <div class="field"><label for="desc">Description</label><textarea id="desc" name="description"><c:out value="${hotel.getDescription()}"/></textarea></div>
    <div class="btn-row">
      <button class="btn btn-primary" type="submit">Enregistrer</button>
      <c:if test="${not empty hotel}"><a class="btn btn-outline" href="${ctx}/hotels/?idHotel=${hotel.id}">Voir comme un client</a></c:if>
    </div>
  </form>
</div>
</section></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>