<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Administration" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <h1>Administration</h1>
  <p><a href="${ctx}/admin/hotels">Hôtels</a> - <a href="${ctx}/admin/utilisateurs">Utilisateurs</a></p>
  <div class="stats">
    <div class="stat"><div class="muted small">Hôtels</div><div class="n">${nbrHotels}</div></div>
    <div class="stat"><div class="muted small">Hôtels à valider</div><div class="n">${nbrHotelEnAttente}</div></div>
    <div class="stat"><div class="muted small">Utilisateurs</div><div class="n">${nbrutilisateurs}</div></div>
    <div class="stat"><div class="muted small">Réservations</div><div class="n">${nbrReservations}</div></div>
  </div>
  <c:if test="${nbrHotelEnAttente > 0}"><div class="alert alert-info">${nbrHotelEnAttente} hôtel(s) attendent une validation. <a href="${ctx}/admin/hotels?statut=en_attente">Les voir</a></div></c:if>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>