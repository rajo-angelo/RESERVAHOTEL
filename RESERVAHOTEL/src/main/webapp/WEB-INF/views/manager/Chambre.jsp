<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Mes chambres" scope="request"/>
<c:set var="activeMenu" value="rooms" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<%@ include file="/WEB-INF/views/common/manager-sidebar.jspf" %>
<div class="btn-row" style="justify-content:space-between"><h1>Mes chambres</h1><a class="btn btn-primary" href="${ctx}/manager/chambre/enregistrer">Ajouter une chambre</a></div>
<c:choose>
  <c:when test="${empty chambres}"><div class="empty">Vous n'avez pas encore de chambre. Ajoutez la première.</div></c:when>
  <c:otherwise>
    <div class="table-wrap"><table>
      <thead><tr><th></th><th>Chambre</th><th>Type</th><th>Capacité</th><th>Prix / nuit</th><th>État</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="c" items="${chambres}">
        <tr>
          <td>
             <c:choose>
            	<c:when test="${not empty c.getPhotoPrincipale()}"><img class="thumb" style="width:96px;border-radius:6px" src="${ctx}/photo?idPhoto=${c.getPhotoPrincipale().getId()}" alt=""></c:when>
            	<c:otherwise><div class="ph sm"><c:out value="${r.nom.substring(0,1)}"/></div></c:otherwise>
           	</c:choose> 
          </td>
          <td><c:out value="${c.getNom()}"/></td><td><c:out value="${c.getType()}"/></td><td>${c.getCapacite()}</td>
          <td><fmt:formatNumber value="${c.getPrix()}" pattern="#,##0"/> Ar</td>
          <td><span class="badge ${c.getStatut().equals('disponible') ? 'badge-actif' : 'badge-inactif'}"></span></td>
          <td class="right">
            <a class="btn btn-outline btn-sm" href="${ctx}/manager/chambre/modifier/${c.getId()}">Modifier</a>
            <form action="${ctx}/manager/chambre/delete/${c.getId()}" method="post" data-confirm="Supprimer cette chambre ?"><button class="btn btn-danger btn-sm" type="submit">Supprimer</button></form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table></div>
  </c:otherwise>
</c:choose>
</section></div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>