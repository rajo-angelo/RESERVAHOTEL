<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Hôtels" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <h1>Nos hôtels</h1>
  <form class="search flat" action="${ctx}/hotels" method="get" role="search">
    <div class="field" style="margin:0"><label for="ville">Ville</label><input id="ville" name="ville" value="<c:out value='${param.ville}'/>"></div>
    <div class="field" style="margin:0"><label for="depart">Départ</label><input id="depart" type="datetime-local" name="depart" value="<c:out value='${reservation.getDateDepart()}'/>"></div>
    <div class="field" style="margin:0"><label for="arrive">Arrivée</label><input id="arrive" type="datetime-local" name="arrive" value="<c:out value='${reservation.getDateExpiration()}'/>"></div>

    <div class="field" style="margin:0"><label for="personnes">Personnes</label><input id="personnes" type="number" name="personnes"  value="${empty reservation.getPersonnes() ? 1 : reservation.getPersonnes()}"></div>
   <div>
   		<button class="btn btn-primary" type="submit">Filtrer</button>
    	<button class="btn btn-danger btn-sm" type="reset">Annuler</button>
    </div> 
  </form>

  <c:choose>
    <c:when test="${empty hotels}">
      <div class="empty">Aucun hôtel ne correspond à votre recherche. Essayez d'autres dates ou une autre ville.</div>
    </c:when>
    <c:otherwise>
      <p class="muted">${hotels.size()} hôtel(s) trouvé(s)</p>
      <div class="grid">
        <c:forEach var="h" items="${hotels}">
          <article class="hotel-card">
           <a href="${ctx}/hotels/?idHotel=${h.getId()}&arrive=${reservation.getDateExpiration()}&amp;depart=${reservation.getDateDepart()}&amp;personnes=${param.personnes}" aria-label="Voir ${h.getNom()}">
              <c:choose>
 				<c:when test="${not empty h.getPhotoPrincipale()}"><img class="thumb" src="${ctx}/photo?idPhoto=${h.getPhotoPrincipale().getId()}" alt="" loading="lazy"></c:when>
                <c:otherwise><div class="ph"><c:out value="${h.getNom().substring(0,1)}"/></div></c:otherwise>
              </c:choose>
            </a> 
            <div class="body">
              <h3><c:out value="${h.getNom()}"/></h3>
              <span class="muted"><c:out value="${h.getVille()}"/></span>
              <span class="price">À partir de <fmt:formatNumber value="100000" pattern="#,##0"/> Ar / heur</span>
              <a class="btn btn-outline" href="${ctx}/hotels/?idHotel=${h.getId()}&arrive=${reservation.getDateExpiration()}&amp;depart=${reservation.getDateDepart()}&amp;personnes=${param.personnes}">Voir les chambres</a>
            </div>
          </article>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>