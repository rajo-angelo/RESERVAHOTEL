<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Utilisateurs (admin)" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <h1>Utilisateurs</h1>
  <form class="btn-row" action="${ctx}/admin/utilisateurs" method="get" style="margin-bottom:1rem">
    <label for="role">Rôle</label>
    <select id="role" name="role" style="width:auto" onchange="this.form.submit()">
      <option value="">Tous</option>
      <option value="client" ${param.role == 'client' ? 'selected' : ''}>Clients</option>
      <option value="manager" ${param.role == 'manager' ? 'selected' : ''}>Managers</option>
      <option value="admin" ${param.role == 'admin' ? 'selected' : ''}>Admins</option>
    </select>
  </form>
  <c:choose>
    <c:when test="${empty utilisateurs}"><div class="empty">Aucun utilisateur.</div></c:when>
    <c:otherwise>
      <div class="table-wrap"><table>
        <thead><tr><th>Nom</th><th>Email</th><th>Rôle</th><th>Inscrit le</th></tr></thead>
        <tbody><c:forEach var="u" items="${utilisateurs}">
          <tr><td><c:out value="${u.getNom()}"/></td><td><c:out value="${u.getEmail()}"/></td><td><c:out value="${u.getRole()}"/></td><td>${u.getDateInscription()}</td></tr>
        </c:forEach></tbody>
      </table></div>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>