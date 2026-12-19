<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Connexion" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jspf" %>
<div class="container">
  <div class="form-card">
    <h1>Trouver votre compte</h1>
        <p>
       Saisissez ici votre email, puis il y a un code à 6 chiffres a été envoyé à
        votre email. Il est valable 10 minutes.
    </p>
    <c:if test="${not empty info}"><div class="alert alert-ok"> <c:out value="${info }"></c:out> </div></c:if>
    <c:if test="${not empty erreur}"><div class="alert alert-error" role="alert"><c:out value="${erreur}"/></div></c:if>
    <form action="${ctx}/verification" method="post">
    	<input type="hidden" name="action" value="trouver">
      	<div class="field"><label for="email">Email</label>
         <input type="email" name="email" 
                autocomplete="one-time-code" required autofocus></div>
      <button class="btn btn-primary" type="submit" style="width:100%">Trouver</button>
    </form>
  </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jspf" %>
