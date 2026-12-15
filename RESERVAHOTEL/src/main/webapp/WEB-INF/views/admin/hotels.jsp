<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Hôtels (admin)" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <h1>Hôtels</h1>
  <form class="btn-row" action="${ctx}/admin/hotels" method="get" style="margin-bottom:1rem">
    <label for="statut">Statut</label>
    <select id="statut" name="statut" style="width:auto" onchange="this.form.submit()">
      <option value="">Tous</option>
      <option value="en_attente" ${param.statut == 'en_attente' ? 'selected' : ''}>En attente</option>
      <option value="valide" ${param.statut == 'valide' ? 'selected' : ''}>Validé</option>
      <option value="suspendu" ${param.statut == 'suspendu' ? 'selected' : ''}>Suspendu</option>
    </select>
  </form>
  <c:choose>
    <c:when test="${empty hotels}"><div class="empty">Aucun hôtel pour ce filtre.</div></c:when>
    <c:otherwise>
      <div class="table-wrap"><table>
        <thead><tr><th>Hôtel</th><th>Ville</th><th>Manager</th><th>Statut</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="h" items="${hotels}">
          <tr>
            <td><a href="${ctx}/hotels/${h.getId()}"><c:out value="${h.getNom()}"/></a></td>
            <td><c:out value="${h.getVille()}"/></td>
            <td><c:out value="${h.getManager().getNom()}"/></td>
            <td><span class="badge badge-${h.getStatut()}"></span></td>
            <td class="right">
              <c:if test="${h.statut != 'valide'}">
                <form action="${ctx}/admin/hotels" method="post">
	                <input name="statut" value="valide" type="hidden">
	                <input name="id" value="${h.getId()}" type="hidden">
                <button class="btn btn-primary btn-sm" type="submit">Valider</button>
                </form>
              </c:if>
              <c:if test="${h.statut != 'suspendu'}">
                <form action="${ctx}/admin/hotels" method="post" data-confirm="Suspendre cet hôtel ? Il ne sera plus visible.">
                <input name="statut" value="suspendu" type="hidden">
                <input name="id" value="${h.getId()}" type="hidden">
                <button class="btn btn-danger btn-sm" type="submit">Suspendre</button>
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