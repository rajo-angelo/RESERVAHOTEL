<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Réservations" scope="request"/>
<c:set var="activeMenu" value="bookings" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/manager-sidebar.jspf" %>
<h1>Réservations</h1>
<form class="btn-row" action="${ctx}/manager/reservations" method="get" style="margin-bottom:1rem">
  <label for="statut">Statut</label>
  <select id="statut" name="statut" style="width:auto" onchange="this.form.submit()">
    <option value="">Tous</option>
    <option value="en_attente" ${reservation.getStatut() == 'en_attente' ? 'selected' : ''}>En attente</option>
    <option value="confirmee" ${reservation.getStatut() == 'confirmee' ? 'selected' : ''}>Confirmée</option>
    <option value="en_cours" ${reservation.getStatut() == 'en_cours' ? 'selected' : ''}>En cours</option>
    <option value="refusee" ${reservation.getStatut() == 'refusee' ? 'selected' : ''}>Refusée</option>
    <option value="annulee" ${reservation.getStatut() == 'annulee' ? 'selected' : ''}>Annulée</option>
    <option value="expiree" ${reservation.getStatut() == 'expiree' ? 'selected' : ''}>Expirée</option>
    <option value="terminee" ${reservation.getStatut() == 'terminee' ? 'selected' : ''}>Terminée</option>
  </select>
  <noscript><button class="btn btn-outline btn-sm" type="submit">Filtrer</button></noscript>
</form>
<c:choose>
  <c:when test="${empty reservations}"><div class="empty">Aucune réservation pour ce filtre.</div></c:when>
  <c:otherwise>
    <div class="table-wrap"><table>
      <thead><tr><th>Client</th><th>Chambre</th><th>Départ</th><th>Arrivée</th><th>Personnes</th><th>Prix</th><th>Statut</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="b" items="${reservations}">
        <tr>
          <td><c:out value="${b.getClient().getNom()}"/></td><td><c:out value="${b.getChambre().getNom()}"/></td>
          <td>${b.getDateDepart()}</td><td>${b.getDateExpiration()}</td><td>${b.getChambre().getCapacite()}</td>
          <td><fmt:formatNumber value="${b.getPrixTotal()}" pattern="#,##0"/> Ar</td>
          <td><span class="badge badge-${b.getStatut()}"></span></td>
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
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table></div>
  </c:otherwise>
</c:choose>
</section></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>