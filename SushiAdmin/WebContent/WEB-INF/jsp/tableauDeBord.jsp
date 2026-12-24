<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Tableau de bord" actif="bord">
<div class="titre"><div><h1>Tableau de bord</h1><p>${enCours > 0 ? enCours : 'Aucune'}&#32;${enCours > 1 ? 'commandes en cours' : 'commande en cours'}</p></div><a class="bouton fort" href="${pageContext.request.contextPath}/commandes"><s:icone nom="chef-hat"/>Ouvrir la cuisine</a></div>
<c:set var="ecart" value="${precedente > 0 ? (semaine - precedente) * 100 / precedente : 0}"/>
<div class="chiffres">
	<div><span>Ventes du jour</span><strong><s:prix valeur="${stats.chiffreAffairesJour}"/></strong><em>${stats.nombreCommandesJour}&#32;${stats.nombreCommandesJour > 1 ? 'commandes' : 'commande'}</em></div>
	<div><span>Sept derniers jours</span><strong><s:prix valeur="${semaine}"/></strong><c:choose><c:when test="${precedente > 0}"><em class="${ecart < 0 ? 'baisse' : 'hausse'}"><s:icone nom="${ecart < 0 ? 'trending-down' : 'trending-up'}"/>${ecart < 0 ? '' : '+'}<fmt:formatNumber value="${ecart}" maxFractionDigits="0"/> % sur une semaine</em></c:when><c:otherwise><em>pas encore de comparaison</em></c:otherwise></c:choose></div>
	<div><span>Panier moyen</span><strong><s:prix valeur="${stats.panierMoyen}"/></strong><em>${stats.nombreCommandes} commandes au total</em></div>
	<div><span>Couverts ce jour</span><strong>${couverts}</strong><em>${tables.size()}&#32;${tables.size() > 1 ? 'tables réservées' : 'table réservée'}</em></div>
</div>
<c:set var="max" value="1"/><c:forEach items="${jours}" var="j"><c:if test="${j.value > max}"><c:set var="max" value="${j.value}"/></c:if></c:forEach>
<div class="mosaique">
	<section class="bloc large"><header><h2>Ventes des 14 derniers jours</h2><small>en euros TTC</small></header>
		<ol class="barres"><c:forEach items="${jours}" var="j" varStatus="i"><li class="${i.last ? 'jour' : ''}"><b><fmt:formatNumber value="${j.value}" maxFractionDigits="0"/></b><i style="height:${100 * j.value / max}%"></i><span>${j.key.dayOfMonth}/${j.key.monthValue}</span></li></c:forEach></ol>
	</section>
	<section class="bloc"><header><h2>Tables du jour</h2><a href="${pageContext.request.contextPath}/reservations">Toutes</a></header>
		<c:if test="${empty tables}"><p class="vide">Aucune réservation aujourd’hui.</p></c:if>
		<ul class="liste"><c:forEach items="${tables}" var="r"><li><b class="heure"><c:out value="${r.heure}"/></b><span><c:out value="${r.client}"/><small>${r.nbPersonnes}&#32;${r.nbPersonnes > 1 ? 'personnes' : 'personne'}</small></span><s:statut valeur="${r.statut}"/></li></c:forEach></ul>
	</section>
	<section class="bloc large"><header><h2>Les plus commandés</h2></header>
		<c:set var="premier" value="1"/><c:forEach items="${stats.topSushis}" var="t" varStatus="i"><c:if test="${i.first}"><c:set var="premier" value="${t.value}"/></c:if></c:forEach>
		<ul class="rangs"><c:forEach items="${stats.topSushis}" var="t"><li><span><c:out value="${t.key}"/></span><span class="jauge"><i style="width:${100 * t.value / premier}%"></i></span><b>${t.value}</b></li></c:forEach></ul>
	</section>
	<section class="bloc"><header><h2>À réapprovisionner</h2><a href="${pageContext.request.contextPath}/sushis">Stocks</a></header>
		<c:if test="${empty stats.alertesStock}"><p class="vide"><s:icone nom="circle-check"/>Tous les stocks sont bons.</p></c:if>
		<ul class="liste"><c:forEach items="${stats.alertesStock}" var="p"><li><span><c:out value="${p.nom}"/></span><em class="pastille ${p.enRupture ? 'rouge' : 'ambre'}">${p.enRupture ? 'épuisé' : 'reste '.concat(p.stock)}</em></li></c:forEach></ul>
	</section>
</div>
</s:page>
