<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Photos" scope="request"/>
<c:set var="activeMenu" value="photos" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/manager-sidebar.jspf" %>
<h1>Photos</h1>
<c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
<div class="form-card wide" style="margin:0 0 2rem">
  <form action="${ctx}/manager/photos/upload" method="post" enctype="multipart/form-data">
    <div class="field"><label for="cible">Ajouter à</label>
      <select id="cible" name="idChambre">
        <option value="">L'hôtel (photos générales)</option>
        <c:forEach var="r" items="${chambres}"><option value="${r.getId()}">Chambre : <c:out value="${r.getNom()}"/></option></c:forEach>
      </select></div>
    <div class="field"><label for="fichiers">Images (JPG, PNG ou WebP, 2 Mo maximum chacune)</label>
      <input id="fichiers" type="file" name="photos" accept="image/jpeg,image/png,image/webp" multiple required></div>
    <button class="btn btn-primary" type="submit">Téléverser</button>
  </form>
</div>
<c:choose>
  <c:when test="${empty photos}"><div class="empty">Aucune photo pour le moment.</div></c:when>
  <c:otherwise>
    <div class="thumbs">
      <c:forEach var="p" items="${photos}">
        <figure>
          <img class="thumb" src="${ctx}/photo?idPhoto=${p.getId()}" alt="" loading="lazy">
          <figcaption>
            <span class="small muted">${empty p.getIdChambre() ? 'Hôtel' : 'Chambre'} <c:if test="${p.isEstPrincipale()}"> - principale</c:if></span>
            <div class="btn-row">
              <c:if test="${not p.isEstPrincipale()}">
              	<form action="${ctx}/manager/photos/principale" method="post">
              	<input type="hidden" name="idPhoto" value='<c:out value="${p.getId() }"></c:out>'>
	              <c:if test="${empty p.getIdChambre() }">  	 
	              	<input type="hidden" name="cible" value="hotel">	 	
	              </c:if>
	              <c:if test="${not empty p.getIdChambre() }"> 
	             	 <input type="hidden" name="cible" value="chambre">
	              	 <input type="hidden" name="idChambre" value='<c:out value="${p.getIdChambre() }"></c:out>'>
	              </c:if> 
	            <button class="btn btn-outline btn-sm" type="submit">Principale</button></form>  
              </c:if>
              <form action="${ctx}/manager/photos/supprimer" method="post" data-confirm="Supprimer cette photo ?">
                 <input type="hidden" name="idPhoto" value='<c:out value="${p.getId() }"></c:out>'>
	              <c:if test="${empty p.getIdChambre() }">  	 
	              	<input type="hidden" name="cible" value="hotel">	 	
	              </c:if>
	              <c:if test="${not empty p.getIdChambre() }"> 
	             	 <input type="hidden" name="cible" value="chambre">
	              	 <input type="hidden" name="idChambre" value='<c:out value="${p.getIdChambre() }"></c:out>'>
	              </c:if> 
              <button class="btn btn-danger btn-sm" type="submit">Supprimer</button>
              </form>
            </div>
          </figcaption>
        </figure>
      </c:forEach>
    </div>
  </c:otherwise>
</c:choose>
</section></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>