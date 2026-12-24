<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Réservations" actif="reservations">
<div class="titre"><div><h1>Réservations</h1><p>30 couverts au maximum par créneau</p></div></div>
<div class="outils"><nav class="segments" aria-label="Période"><a href="${pageContext.request.contextPath}/reservations"${param.vue == 'passees' ? '' : ' aria-current="true"'}>À venir</a><a href="${pageContext.request.contextPath}/reservations?vue=passees"${param.vue == 'passees' ? ' aria-current="true"' : ''}>Passées</a></nav></div>
<c:if test="${empty reservations}"><div class="bloc vide"><s:icone nom="calendar-days"/><p>Aucune réservation ici.</p></div></c:if>
<c:set var="jour" value=""/>
<c:forEach items="${reservations}" var="r">
	<c:if test="${r.date != jour}"><c:set var="jour" value="${r.date}"/><h2 class="jour-titre"><s:date valeur="${r.date}"/></h2></c:if>
	<div class="bande"><b class="heure"><c:out value="${r.heure}"/></b><span><strong><c:out value="${r.client}"/></strong><small>${r.nbPersonnes}&#32;${r.nbPersonnes > 1 ? 'personnes' : 'personne'}, <a href="tel:<c:out value='${r.telephone}'/>"><c:out value="${r.telephone}"/></a></small></span><s:statut valeur="${r.statut}"/>
	<c:if test="${r.statut != 'annulee'}"><form method="post" action="${pageContext.request.contextPath}/reservations"><s:jeton id="${r.id}"/><c:if test="${r.statut == 'en attente'}"><button name="statut" value="confirmee" class="bouton fort">Confirmer</button></c:if><button name="statut" value="annulee" class="bouton nu" data-confirmer="Annuler la réservation de <c:out value='${r.client}'/> ?" data-bouton="Annuler la réservation">Annuler</button></form></c:if></div>
</c:forEach>
</s:page>
