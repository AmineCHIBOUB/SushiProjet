<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="commande" required="true" type="java.lang.Object" %>
<article class="facture">
	<header>
		<div><strong class="marque"><svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#D93B21"/><circle cx="16" cy="16" r="9.5" fill="#fff"/><circle cx="16" cy="16" r="4.6" fill="#D93B21"/></svg>Tapis Rond</strong><br>12 rue du Port, 33000 Bordeaux<br>Restaurant fictif</div>
		<div class="droite"><strong>Facture <c:out value="${commande.numeroFacture}"/></strong><br><s:date valeur="${commande.date}"/><c:if test="${commande.annulee}"><br><s:statut valeur="annulee"/></c:if></div>
	</header>
	<p><c:out value="${commande.client}"/><c:if test="${not empty commande.adresse}"><br><c:out value="${commande.adresse}"/></c:if></p>
	<s:lignes commande="${commande}"/>
	<dl class="totaux">
		<dt>Total HT</dt><dd><s:prix valeur="${commande.totalHT}"/></dd>
		<dt>TVA 10 %</dt><dd><s:prix valeur="${commande.montantTVA}"/></dd>
		<dt class="fort">Total TTC</dt><dd class="fort"><s:prix valeur="${commande.total}"/></dd>
	</dl>
</article>
