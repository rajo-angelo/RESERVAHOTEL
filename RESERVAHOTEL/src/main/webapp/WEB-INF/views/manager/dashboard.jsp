<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Tableau de bord" scope="request"/>
<c:set var="activeMenu" value="dashboard" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/manager-sidebar.jspf" %>
<h1><c:out value="${hotel.getNom()}"/> <span class="badge badge-${hotel.getStatut()}"></span></h1>
<c:if test="${hotel.getStatut() == 'non_validee'}">
  <div class="alert alert-info">Votre hôtel est en cours de vérification. Vous pouvez déjà ajouter vos chambres et vos photos. Les clients le verront après validation.</div>
</c:if>
<div class="stats">
  <div class="stat"><div class="muted small">Demandes à traiter</div><div class="n">${enAttente.size()}</div></div>
  <div class="stat"><div class="muted small">Chambres occupées aujourd'hui</div><div class="n">${arrivees.size()} / ${hotel.getChambres().size()}</div></div>
  <div class="stat"><div class="muted small">Revenus du mois</div><div class="n"><fmt:formatNumber value="${revenusMois}" pattern="#,##0"/> Ar</div></div>
</div>

<h2>Réservations à traiter</h2>
<c:choose>
  <c:when test="${empty enAttente}"><div class="empty">Aucune demande en attente.</div></c:when>
  <c:otherwise>
    <div class="table-wrap"><table>
      <thead><tr><th>Client</th><th>Chambre</th><th>Arrivée</th><th>Départ</th><th>Prix</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="b" items="${enAttente}">
        <tr>
          <td><c:out value="${b.getClient().getNom()}"/></td><td><c:out value="${b.getChambre().getNom()}"/></td>
          <td>${b.getDateExpiration()}</td><td>${b.dateDepart}</td>
          <td><fmt:formatNumber value="${b.getPrixTotal()}" pattern="#,##0"/> Ar</td>
          <td class="right">
            <c:if test="${b.getStatut() == 'en_attente'}">
              <form action="${ctx}/manager/reservations" method="post">
              	<input  type="hidden" value="confirmee" name="action">
              	<input type="hidden"  value='<c:out value="${b.getId() }"></c:out>' name="id">
              	<button class="btn btn-primary btn-sm" type="submit">Confirmer</button>
              </form>
              <form action="${ctx}/manager/reservations" method="post" data-confirm="Refuser cette demande ?">
              	<input type="hidden"  value="refusee" name="action">
              	<input  type="hidden" value='<c:out value="${b.getId() }"></c:out>' name="id">
              	<button class="btn btn-danger btn-sm" type="submit">Refuser</button>
              </form>
            </c:if>
        </tr>
      </c:forEach>
      </tbody>
    </table></div>
  </c:otherwise>
</c:choose>

<h2 class="mt">Arrivées du jour</h2>
<c:choose>
  <c:when test="${empty arrivees}"><div class="empty">Aucune arrivée prévue aujourd'hui.</div></c:when>
  <c:otherwise>
    <div class="table-wrap"><table>
      <thead><tr><th>Client</th><th>Chambre</th><th>Départ</th><th>Personnes</th></tr></thead>
      <tbody><c:forEach var="b" items="${arrivees}">
        <tr><td><c:out value="${b.getClient().getNom()}"/></td><td><c:out value="${b.getChambre().getNom()}"/></td><td>${b.getDateDepart()}</td><td>${b.getPersonnes()}</td></tr>
      </c:forEach></tbody>
    </table></div>
  </c:otherwise>
</c:choose>
</section></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>