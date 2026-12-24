<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<c:choose><c:when test="${param.vue == 'historique'}">
<s:page titre="Commandes" actif="historique">
<div class="titre"><div><h1>Commandes</h1><p>${commandes.size()} depuis l’ouverture</p></div><a class="bouton" href="${pageContext.request.contextPath}/commandes?action=export"><s:icone nom="download"/>Exporter en CSV</a></div>
<div class="outils"><label class="recherche"><s:icone nom="search"/><input type="search" data-filtre="historique" placeholder="Client ou numéro de facture" aria-label="Chercher une commande"></label></div>
<section class="bloc plein"><div class="deroule"><table id="historique"><thead><tr><th>Facture</th><th>Date</th><th>Client</th><th>Mode</th><th class="n">Plats</th><th class="n">Total</th><th>État</th></tr></thead><tbody>
<c:forEach items="${commandes}" var="c"><tr><td><a href="${pageContext.request.contextPath}/commandes?id=${c.id}"><c:out value="${c.numeroFacture}"/></a></td><td><s:date valeur="${c.date}"/></td><td><c:out value="${c.client}"/></td><td><c:out value="${c.livraison.nom}"/></td><td class="n">${c.nombreArticles}</td><td class="n"><s:prix valeur="${c.total}"/></td><td><s:statut valeur="${c.statut}"/></td></tr></c:forEach>
</tbody></table></div><p class="vide" hidden>Aucune commande ne correspond.</p></section>
</s:page>
</c:when><c:otherwise>
<s:page titre="Cuisine" actif="commandes">
<div class="titre"><div><h1>Cuisine</h1><p>Les nouvelles commandes arrivent toutes seules.</p></div></div>
<div class="passe" id="passe" data-direct>
	<c:set var="n" value="0"/><c:forEach items="${commandes}" var="c"><c:if test="${c.statut == 'en attente'}"><c:set var="n" value="${n + 1}"/></c:if></c:forEach>
	<section class="${n == 0 ? 'libre' : ''}"><header><h2>À préparer</h2><b>${n}</b></header>
	<c:if test="${n == 0}"><p class="vide">Rien ici pour le moment.</p></c:if>
	<c:forEach items="${commandes}" var="c"><c:if test="${c.statut == 'en attente'}">
		<article class="ticket ${c.minutes >= 30 ? 'tard' : ''}"><header><a href="${pageContext.request.contextPath}/commandes?id=${c.id}">N° ${c.id}</a><span class="attente-min"><s:icone nom="clock"/>${c.minutes < 60 ? c.minutes : 60}${c.minutes < 60 ? '' : '+'} min</span></header>
			<p><b><c:out value="${c.client}"/></b><br><c:out value="${c.livraison.nom}"/>, ${empty c.heure ? 'dès que possible' : 'pour '.concat(c.heure)}</p>
			<ul><c:forEach items="${c.lignes}" var="l"><li><b>${l.quantite}</b><c:out value="${l.nom}"/></li></c:forEach></ul>
			<c:if test="${not empty c.note}"><p class="precision"><s:icone nom="message-square"/><c:out value="${c.note}"/></p></c:if>
			<form method="post" action="${pageContext.request.contextPath}/commandes"><s:jeton id="${c.id}"/><button name="statut" value="en preparation" class="bouton fort"><s:icone nom="chef-hat"/>Lancer en cuisine</button><button name="statut" value="annulee" class="bouton nu" data-confirmer="Annuler la commande n° ${c.id} ? Les plats retournent en stock." data-bouton="Annuler la commande">Annuler</button></form>
		</article></c:if></c:forEach></section>
	<c:set var="n" value="0"/><c:forEach items="${commandes}" var="c"><c:if test="${c.statut == 'en preparation'}"><c:set var="n" value="${n + 1}"/></c:if></c:forEach>
	<section class="${n == 0 ? 'libre' : ''}"><header><h2>En cuisine</h2><b>${n}</b></header>
	<c:if test="${n == 0}"><p class="vide">Rien ici pour le moment.</p></c:if>
	<c:forEach items="${commandes}" var="c"><c:if test="${c.statut == 'en preparation'}">
		<article class="ticket ${c.minutes >= 30 ? 'tard' : ''}"><header><a href="${pageContext.request.contextPath}/commandes?id=${c.id}">N° ${c.id}</a><span class="attente-min"><s:icone nom="clock"/>${c.minutes < 60 ? c.minutes : 60}${c.minutes < 60 ? '' : '+'} min</span></header>
			<p><b><c:out value="${c.client}"/></b><br><c:out value="${c.livraison.nom}"/>, ${empty c.heure ? 'dès que possible' : 'pour '.concat(c.heure)}</p>
			<ul><c:forEach items="${c.lignes}" var="l"><li><b>${l.quantite}</b><c:out value="${l.nom}"/></li></c:forEach></ul>
			<c:if test="${not empty c.note}"><p class="precision"><s:icone nom="message-square"/><c:out value="${c.note}"/></p></c:if>
			<form method="post" action="${pageContext.request.contextPath}/commandes"><s:jeton id="${c.id}"/><button name="statut" value="livree" class="bouton fort"><s:icone nom="check"/>Marquer servie</button><button name="statut" value="annulee" class="bouton nu" data-confirmer="Annuler la commande n° ${c.id} ? Les plats retournent en stock." data-bouton="Annuler la commande">Annuler</button></form>
		</article></c:if></c:forEach></section>
</div>
</s:page>
</c:otherwise></c:choose>
