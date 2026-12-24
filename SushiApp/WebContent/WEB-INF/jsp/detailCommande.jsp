<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Ma commande" actif="suivi">
<div class="etroit">
<h1>Votre commande</h1>
<section class="bloc" id="suivi" data-direct>
<c:choose>
	<c:when test="${commande.annulee}"><p><s:statut valeur="annulee"/> Cette commande a été annulée par le restaurant.</p></c:when>
	<c:otherwise>
		<p class="grand">${commande.statut == 'en attente' ? 'La cuisine a bien reçu votre commande.' : commande.statut == 'livree' ? 'Bon appétit !' : 'Vos sushis sont en préparation.'}</p>
		<ol class="etapes"><li class="fait"><s:icone nom="receipt-text"/>Reçue</li><li class="${commande.statut != 'en attente' ? 'fait' : ''}"><s:icone nom="chef-hat"/>En préparation</li><li class="${commande.statut == 'livree' ? 'fait' : ''}"><s:icone nom="circle-check"/>Servie</li></ol>
		<p class="note">${empty commande.heure ? 'Demandée dès que possible.' : 'Demandée pour '.concat(commande.heure).concat('.')} Cette page se met à jour toute seule.</p>
	</c:otherwise>
</c:choose>
</section>
<section class="bloc"><s:lignes commande="${commande}"/><p class="total">Total <strong><s:prix valeur="${commande.total}"/></strong></p></section>
<p class="note">Pour la retrouver depuis un autre appareil, gardez ce code : <b class="secret">${commande.code}</b></p>
<p><a class="bouton" href="${pageContext.request.contextPath}/commandes?action=facture&amp;code=${commande.code}"><s:icone nom="receipt-text"/>Voir la facture</a></p>
</div>
</s:page>
