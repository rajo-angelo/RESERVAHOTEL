<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Accueil" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>

<section class="hero">
  <div class="in">
    <h1>Réservez un hôtel<br>à Madagascar</h1>
    <p>Comparez les hôtels, choisissez votre chambre et réservez pour vos dates.</p>
  </div>
</section>
<h1><c:out value="${message }"></c:out></h1>
<form class="search" action="${ctx}/hotels" method="get" role="search">
  <div class="field" style="margin:0"><label for="ville">Ville</label>
    <input id="ville" name="ville" placeholder="Antananarivo, Nosy Be..."></div>
  <div class="field" style="margin:0"><label for="depart">Départ</label><input id="depart" type="datetime-local" name="depart"></div>
  <div class="field" style="margin:0"><label for="arrive">Arrivée</label><input id="arrive" type="datetime-local" name="arrive"></div>

  <div class="field" style="margin:0"><label for="personnes">Personnes</label>
    <input id="personnes" type="number" name="personnes" min="1" max="20" value="1"></div>
  <button class="btn btn-primary" type="submit">Rechercher</button>
</form>

<div class="container">
  <h2>Hôtels à découvrir</h2>
  <c:choose>
    <c:when test="${empty hotels}">
      <div class="empty">Aucun hôtel n'est encore publié. Revenez bientôt.</div>
    </c:when>
    <c:otherwise>
      <div class="grid">
        <c:forEach var="h" items="${hotels}">
          <article class="hotel-card">
          <a href="${ctx}/hotels/?idHotel=${h.getId()}" aria-label="Voir ${h.getNom()}">
              <c:choose>
                <c:when test="${not empty h.getPhotoPrincipale()}"><img class="thumb" src="${ctx}/photo?idPhoto=${h.getPhotoPrincipale().getId()}" alt="" loading="lazy"></c:when>
                <c:otherwise><div class="ph"><c:out value="${h.getNom().substring(0,1)}"/></div></c:otherwise>
              </c:choose>
            </a>
            <div class="body">
              <h3><c:out value="${h.getNom()}"/></h3>
              <span class="muted"><c:out value="${h.getVille()}"/></span>
              <span class="price">À partir de <fmt:formatNumber value="123.1" pattern="#,##0"/> Ar / heur</span> 
              <a class="btn btn-outline" href="${ctx}/hotels/?idHotel=${h.getId()}">Voir les chambres</a>
            </div>
          </article>
        </c:forEach>
      </div>
      <p class="mt"><a class="btn btn-primary" href="${ctx}/hotels">Voir tous les hôtels</a></p>
    </c:otherwise>
  </c:choose>
</div>

<c:if test="${not empty villes}">
<div class="band"><div class="container">
  <h2>Destinations</h2>
  <div class="cities">
    <c:forEach var="v" items="${villes}">
      <a class="chip" href="${ctx}/hotels?ville=${v.ville}"><c:out value="${v.ville}"/> (${v.nb})</a>
    </c:forEach>
  </div>
</div></div>
</c:if>

<div class="container">
  <h2>Comment ça marche</h2>
  <ol class="steps">
    <li><h3>Cherchez</h3><p>Indiquez la ville, vos dates et le nombre de personnes.</p></li>
    <li><h3>Choisissez</h3><p>Comparez les chambres de l'hôtel : photos, capacité et prix.</p></li>
    <li><h3>Réservez</h3><p>Envoyez votre demande. L'hôtel la confirme et vous suivez son statut dans votre compte.</p></li>
  </ol>
</div>

<div class="container" style="padding-top:0">
  <div class="cta">
    <div><h2>Vous gérez un hôtel ?</h2><p>Publiez vos chambres et recevez des réservations en ligne.</p></div>
    <a class="btn btn-gold" href="${ctx}/partner/register">Inscrire mon hôtel</a>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
