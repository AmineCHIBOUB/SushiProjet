<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Mes commandes" actif="suivi">
<div class="etroit">
<h1>Mes commandes</h1>
<form class="code" action="${pageContext.request.contextPath}/commandes"><label>Retrouver une commande ou une réservation avec son code <input name="code" required maxlength="10" placeholder="K7PQ2MNRTX" autocomplete="off"></label><button class="bouton">Chercher</button></form>
<c:if test="${empty commandes and empty reservations}"><div class="bloc vide"><s:icone nom="receipt-text"/><p>Rien pour l’instant dans ce navigateur.</p><a class="bouton fort" href="${pageContext.request.contextPath}/">Voir la carte</a></div></c:if>
<c:forEach items="${commandes}" var="c">
	<a class="bande" href="${pageContext.request.contextPath}/commandes?code=${c.code}"><span><strong>${c.nombreArticles}&#32;${c.nombreArticles > 1 ? 'plats' : 'plat'}, <s:prix valeur="${c.total}"/></strong><small><s:date valeur="${c.date}"/></small></span><s:statut valeur="${c.statut}"/><s:icone nom="arrow-right"/></a>
</c:forEach>
<c:if test="${not empty reservations}"><h2>Mes tables</h2></c:if>
<c:forEach items="${reservations}" var="r">
	<div class="bande"><span><strong><s:date valeur="${r.date}"/> à <c:out value="${r.heure}"/></strong><small>${r.nbPersonnes}&#32;${r.nbPersonnes > 1 ? 'personnes' : 'personne'}, code <b class="secret">${r.code}</b></small></span><s:statut valeur="${r.statut}"/></div>
</c:forEach>
</div>
</s:page>
