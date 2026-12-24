<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Commande ${commande.id}" actif="historique">
<div class="titre"><div><h1>Commande n° ${commande.id}</h1><p><s:date valeur="${commande.date}"/></p></div><a class="bouton" href="${pageContext.request.contextPath}/commandes?action=facture&amp;id=${commande.id}"><s:icone nom="receipt-text"/>Voir la facture</a></div>
<div class="mosaique">
<section class="bloc large"><s:lignes commande="${commande}"/><p class="total">Total <strong><s:prix valeur="${commande.total}"/></strong></p></section>
<section class="bloc"><header><h2>Client</h2><s:statut valeur="${commande.statut}"/></header><p><b><c:out value="${commande.client}"/></b><c:if test="${not empty commande.adresse}"><br><c:out value="${commande.adresse}"/></c:if></p><p>${empty commande.heure ? 'Dès que possible' : 'Pour '.concat(commande.heure)}</p><c:if test="${not empty commande.note}"><p class="precision"><s:icone nom="message-square"/><c:out value="${commande.note}"/></p></c:if></section>
</div>
</s:page>
