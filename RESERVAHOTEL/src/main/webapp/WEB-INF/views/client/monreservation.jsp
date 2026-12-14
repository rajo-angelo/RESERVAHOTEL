<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Mes réservations" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <h1>Mes réservations</h1>
  <c:choose>
    <c:when test="${empty reservations}">
      <div class="empty">Vous n'avez pas encore de réservation. <a href="${ctx}/hotels">Trouver un hôtel</a></div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap"><table>
        <thead><tr><th>Hôtel</th><th>Chambre</th><th>Départ </th><th>Arrivée</th><th>Durrée</th><th>Total</th><th>Statut</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="r" items="${reservations}">
          <tr>
            <td><c:out value="${r.getChambre().getHotel().getNom()}"/></td>
            <td><c:out value="${r.getChambre().getNom()}"/></td>
            <td>${r.getDateDepart()}</td><td>${r.getDateExpiration()}</td><td>${r.getDurree()}</td>
            <td><fmt:formatNumber value="${r.getPrixTotal()}" pattern="#,##0"/> Ar</td>
            <td><span class="badge badge-${r.getStatut()}"></span></td>
            <td class="right">
              <c:if test="${r.getStatut() == 'en_attente' || r.getStatut() == 'confirmee'}">
                <form action="${ctx}/client/reservations" method="post" data-confirm="Annuler cette réservation ?">
                  <input type="hidden" name="id" value="${r.getId()}">
                  <input type="hidden" name="action" value="annulee">
                  <button class="btn btn-danger btn-sm" type="submit">Annuler</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table></div>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>