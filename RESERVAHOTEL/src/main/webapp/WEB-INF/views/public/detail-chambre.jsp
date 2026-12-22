<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${room.nom} - ${hotel.nom}" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<link rel="stylesheet" href="${ctx}/assets/css/room-detail.css">
<c:url var="urlReserver" value="/booking/new">
  <c:param name="idChambre" value="${chambre.getId()}"/>
  <c:param name="arrive" value="${arrivee}"/>
  <c:param name="depart" value="${depart}"/>
  <c:param name="personnes" value="${personnes}"/>
</c:url>
<div class="container">
  <nav class="crumbs" aria-label="Fil d'Ariane">
    <a href="${ctx}/hotels">Hôtels</a> /
    <a href="${ctx}/hotels/?idHotel=${chambre.getHotel().getId()}"><c:out value="${chambre.getHotel().getNom()}"/></a> /
    <c:out value="${chambre.getNom()}"/>
  </nav>
  <c:if test="${chambre.getHotel().getStatut() != 'valide'}">
    <div class="alert alert-info">Cet hôtel n'est pas encore publié. Vous voyez cette page parce que vous en êtes le gestionnaire ou l'administrateur.</div>
  </c:if>
  <h1><c:out value="${chambre.getNom()}"/></h1>
  <p class="muted"><c:out value="${chambre.getHotel().getNom()}"/>, <c:out value="${chambre.getHotel().getVille()}"/></p>

  <div class="room-layout">
    <div>
      <c:choose>
        <c:when test="${not empty chambre.getPhotos()}">
          <img id="photo-principale" class="photo-main" src="${ctx}/uploads/${photos[0].chemin}" alt="Photo de la chambre <c:out value='${chambre.getNom()}'/>">
          <c:if test="${chambre.getPhotos().size() > 1}">
            <div class="thumb-row">
              <c:forEach var="p" items="${chambre.getPhotos()}" varStatus="st">
                <button type="button" class="thumb-btn" data-full="${ctx}/uploads/${p.chemin}" aria-label="Afficher la photo ${st.count}">
                  <img src="${ctx}/uploads/${p.chemin}" alt="" loading="lazy">
                </button>
              </c:forEach>
            </div>
          </c:if>
        </c:when>
        <c:otherwise><div class="ph" style="aspect-ratio:4/3;border-radius:12px"><c:out value="${chambre.getNom().substring(0,1)}"/></div></c:otherwise>
      </c:choose>

      <h2 class="mt">Description</h2>
      <ul class="facts">
        <li><c:out value="${chambre.getType()}"/></li>
        <li>${chambre.getCapacite()} personne(s) maximum</li>
        <li><c:out value="${chambre.getHotel().getAdresse()}"/>, <c:out value="${chambre.getHotel().getVille()}"/></li>
      </ul>
      <p><c:out value="${chambre.getDescription()}"/></p>
      <p><a href="${ctx}/hotels/${chambre.getHotel().getId()}">Voir toutes les informations de l'hôtel</a></p>
    </div>

    <aside class="book-card" aria-label="Réservation">
      <div class="price"><fmt:formatNumber value="${chambre.getPrix()}" pattern="#,##0"/> Ar <span class="muted small">/ nuit</span></div>
      <c:choose>
        <c:when test="${ chambre.getStatut() == 'non_disponible'}">
        <a class="btn btn-primary mt" href="${ctx}/reservation/creer?idChambre=${c.getId()}&amp;arrive=${reservation.getDateExpiration()}&amp;depart=${reservation.getDateDepart()}&amp;personnes=${param.personnes}">Réserver</a>
   <!--        <div class="alert alert-info mt">Cette chambre n'est pas ouverte à la réservation pour le moment.</div> -->
        </c:when>
        <c:otherwise>
          <form class="mt" action="${ctx}/chambre?idChambre=${chambre.getId()}" method="get">
            <div class="two">
              <div class="field"><label for="arrivee">Arrivée</label><input id="arrivee" type="datetime-local" name="arrivee" value="${param.arrive}" required></div>
              <div class="field"><label for="depart">Départ</label><input id="depart" type="datetime-local" name="depart" value="${param.depart}" required></div>
            </div>
            <div class="field"><label for="personnes">Personnes</label>
              <input id="personnes" type="number" name="personnes" min="1" max="${chambre.getCapacite()}" value="${param.personnes}" required></div>
            <button class="btn btn-outline" type="submit" style="width:100%">Vérifier la disponibilité</button>
          </form>

          <c:if test="${not empty erreurDates}">
            <div class="alert alert-error mt" role="alert"><c:out value="${erreurDates}"/></div>
          </c:if>
          <c:if test="${not empty libre && libre}">
            <div class="alert alert-ok mt" role="status">
              Disponible du ${param.arrivee} au ${param.depart}.<br>
              ${nuits} nuit(s) : <strong>total <fmt:formatNumber value="${reservation.getPrixTotal()}" pattern="#,##0"/> Ar</strong>
            </div>
            <a class="btn btn-primary" style="width:100%" href="${ctx}/reservation/creer?idChambre=${c.getId()}&amp;arrive=${reservation.getDateExpiration()}&amp;depart=${reservation.getDateDepart()}&amp;personnes=${param.personnes}">Réserver cette chambre</a>ç
          </c:if>
          <c:if test="${not empty libre && !libre}">
            <div class="alert alert-error mt" role="alert">Cette chambre est déjà réservée sur ces dates. Essayez d'autres dates.</div>
          </c:if>
          <c:if test="${empty libre && empty erreurDates}">
            <p class="muted small mt">Choisissez vos dates pour voir le total et réserver.</p>
          </c:if>
        </c:otherwise>
      </c:choose>
    </aside>
  </div>
  

  <c:if test="${not empty autres}">
    <h2 class="mt">Autres chambres de l'hôtel</h2>
    <div class="grid">
      <c:forEach var="r" items="${autres}">
        <article class="hotel-card"><div class="body">
          <h3><a href="${ctx}/rooms/${r.id}"><c:out value="${r.getNom()}"/></a></h3>
          <span class="muted"><c:out value="${r.getType()}"/> - jusqu'à ${r.getCapacite()} personne(s)</span>
          <span class="price"><fmt:formatNumber value="${r.getPrix()}" pattern="#,##0"/> Ar / nuit</span>
          <a class="btn btn-outline" href="${ctx}/chambre?idChambre=${r.getId()}">Voir le détail</a>
        </div></article>
      </c:forEach>
    </div>
  </c:if>
</div>
<script src="${ctx}/assets/js/room-detail.js"></script>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>