<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Réserver" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <div class="form-card wide">
    <h1>Réserver une chambre</h1>
    <div class="summary"><dl>
      <dt>Hôtel</dt><dd><c:out value="${reservation.getChambre().gethotel().getNom()}"/>, <c:out value="${reservation.getChambre().gethotel().getVille()}"/></dd>
      <dt>Chambre</dt><dd><c:out value="${reservation.getChambre().getNom()}"/> (<c:out value="${reservation.getChambre().getType()}"/>)</dd>
      <dt>Capacité</dt><dd>${reservation.getChambre().getCapacite()} personne(s)</dd>
      <dt>Prix</dt><dd><fmt:formatNumber value="${reservation.getChambre().getPrix()}" pattern="#,##0"/> Ar / heur</dd>
    </dl></div>
    <c:if test="${not empty message}"><div class="alert alert-error" role="alert"><c:out value="${message}"/></div></c:if>
    <form action="${ctx}/reservation/creer" method="post" data-price="${room.prixParNuit.toPlainString()}">
      <input type="hidden" name="idChambre" value="${reservation.getChambre().getId()}">
      <div class="two">
        <div class="field"><label for="depart">Départ</label><input id="depart" type="datetime-local" name="depart" value="<c:out value='${reservation.getDateDepart()}'/>" required></div>
        <div class="field"><label for="arrive">Arrivée</label><input id="arrive" type="datetime-local" name="arrive" value="<c:out value='${reservation.getDateExpiration()}'/>" required></div>

      </div>
      <div class="field"><label for="nb">Nombre de personnes</label>
        <input id="nb" type="number" name="nbPersonnes" min="1" max="${reservation.getChambre().getCapacite()}" value="${empty param.personnes ? 1 : param.personnes}" required></div>
      <p><strong>Total estimé : <span id="total"> <c:out value="${ reservation.getPrixTotal()} }"></c:out> </span></strong></p>
      <p class="muted small">Votre demande sera en attente jusqu'à la confirmation de l'hôtel.</p>
      <div class="btn-row">
        <button class="btn btn-primary" type="submit">Envoyer la demande</button>
        <a class="btn btn-outline" href="${ctx}/hotels/?idHotel=${reservation.getChambre().gethotel().getId()}">Retour</a>
      </div>
    </form>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>