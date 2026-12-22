<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${hotel.nom}" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <c:if test="${hotel.getStatut() != 'valide'}">
    <div class="alert alert-info">Cet hôtel n'est pas encore visible du public. Vous le voyez parce que vous en êtes le gestionnaire ou l'administrateur.</div>
  </c:if>
  <h1><c:out value="${hotel.getNom()}"/></h1>
  <p class="muted"><c:out value="${hotel.getAdresse()}"/>, <c:out value="${hotel.getVille()}"/>
    <%-- <c:if test="${not empty hotel.telephone}"> - Tél. <c:out value="${hotel.telephone}"/></c:if></p> --%>

	<div class="gallery">
    <c:choose>
      <c:when test="${not empty hotel.getPhotos()}">
        <img src="${ctx}/photo?idPhoto=${hotel.getPhotoPrincipale().getId()}" alt="Photo principale de ${hotel.getNom()}">
        <div class="side">
          <c:forEach var="photo" items="${hotel.getPhotos()}" begin="1" end="2">
            <img src="${ctx}/photo?idPhoto=${photo.getId()}" alt="" loading="lazy">
          </c:forEach>
        </div>
      </c:when>
      <c:otherwise><div class="ph"><c:out value="${hotel.nom.substring(0,1)}"/></div></c:otherwise>
    </c:choose>
  </div>

  <h2>À propos</h2>
  <p><c:out value="${hotel.getDescription()}"/></p>

  <h2 class="mt">Chambres</h2>
  <form class="search flat" action="${ctx}/hotels/" method="get">
	<input value='<c:out value="${hotel.getId()}" ></c:out>' name="idHotel" hidden>
     <div class="field" style="margin:0"><label for="depart">Départ</label><input id="depart" type="datetime-local" name="depart" value="<c:out value='${reservation.getDateDepart()}'/>"></div>
    <div class="field" style="margin:0"><label for="arrive">Arrivée</label><input id="arrive" type="datetime-local" name="arrive" value="<c:out value='${reservation.getDateExpiration()}'/>"></div>

    <div class="field" style="margin:0"><label for="personnes">Personnes</label><input id="personnes" type="number" name="personnes"  value="${empty reservation.getPersonnes() ? 1 : reservation.getPersonnes()}"></div>
    <span></span>
    <button class="btn btn-primary" type="submit">Voir la disponibilité</button>
    <button class="btn btn-primary" type="reset">Voir la disponibilité</button>
  </form>

  <c:choose>
    <c:when test="${empty hotel.getChambres()}">
      <div class="empty">Aucune chambre disponible pour ces critères.</div>
    </c:when>
    <c:otherwise>
      <c:forEach var="c" items="${hotel.getChambres()}">
        <article class="room">
        	<a href="${ctx}/chambre?idChambre=${c.getId()}&arrive=${reservation.getDateExpiration()}&amp;depart=${reservation.getDateDepart()}&amp;personnes=${param.personnes}" aria-label="Voir ${c.getNom()}">
           <c:choose>
			<c:when test="${not empty c.getPhotoPrincipale()}">
            	<img class="thumb" src="${ctx}/photo?idPhoto=${c.getPhotoPrincipale().getId()}" alt="" loading="lazy">
            </c:when>
            <c:otherwise><div class="ph"><c:out value="${c.getNom().substring(0,1)}"/></div></c:otherwise>
          </c:choose>
           </a> 
          <div>
            <h3><c:out value="${c.getNom() }"></c:out></h3>
            <p class="muted small"><c:out value="${c.getType()}"/> - jusqu'à ${c.getCapacite()} personne(s)</p>
            <p><c:out value="${c.getDescription()}"/></p>
          </div>
          <div>
            <div class="price"><fmt:formatNumber value="${c.getPrix()}" pattern="#,##0"/> Ar<span class="muted small"> / nuit</span></div>
            <a class="btn btn-primary mt" href="${ctx}/reservation/creer?idChambre=${c.getId()}&amp;arrive=${reservation.getDateExpiration()}&amp;depart=${reservation.getDateDepart()}&amp;personnes=${param.personnes}">Réserver</a>
          </div>
        </article>
      </c:forEach>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
