<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="titre" required="true" %>
<%@ attribute name="actif" required="false" %>
<fmt:setLocale value="fr_FR" scope="request"/>
<!DOCTYPE html>
<html lang="fr">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title><c:out value="${titre}"/> | Tapis Rond</title>
	<link rel="icon" href="${pageContext.request.contextPath}/assets/icone.svg">
	<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
	<script src="${pageContext.request.contextPath}/assets/theme.js"></script>
	<script src="${pageContext.request.contextPath}/assets/site.js" defer></script>
</head>
<body class="client">
<c:if test="${demo}"><p class="demo">Démonstration : le restaurant est fictif, n’entrez pas vos vraies coordonnées. <a href="/SushiAdmin/">Voir le côté restaurant</a></p></c:if>
<header class="haut"><div>
	<a class="marque" href="${pageContext.request.contextPath}/"><svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#D93B21"/><circle cx="16" cy="16" r="9.5" fill="#fff"/><circle cx="16" cy="16" r="4.6" fill="#D93B21"/></svg>Tapis Rond</a>
	<nav aria-label="Menu principal"><a href="${pageContext.request.contextPath}/"${actif == 'menu' ? ' aria-current="page"' : ''}><span>Commander</span></a><a href="${pageContext.request.contextPath}/reservations"${actif == 'reserver' ? ' aria-current="page"' : ''}><span>Réserver</span></a><a href="${pageContext.request.contextPath}/commandes"${actif == 'suivi' ? ' aria-current="page"' : ''}><span>Mes commandes</span></a></nav>
	<c:if test="${actif == 'menu'}"><a class="bouton panier" href="#addition"><s:icone nom="shopping-bag"/><span id="total-haut">Panier</span></a></c:if>
</div></header>
<main>
	<c:if test="${not empty succes}"><p class="message ok" role="status"><s:icone nom="circle-check"/><c:out value="${succes}"/></p></c:if>
	<c:if test="${not empty erreur}"><p class="message ko" role="alert"><s:icone nom="triangle-alert"/><c:out value="${erreur}"/></p></c:if>
	<jsp:doBody/>
</main>
<footer class="bas"><div>
	<p class="marque"><svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#D93B21"/><circle cx="16" cy="16" r="9.5" fill="#fff"/><circle cx="16" cy="16" r="4.6" fill="#D93B21"/></svg>Tapis Rond</p>
	<p><s:icone nom="map-pin"/>12 rue du Port, 33000 Bordeaux</p>
	<p><s:icone nom="clock"/>Tous les jours, 12 h à 14 h 30 et 19 h à 23 h</p>
	<p><s:icone nom="phone"/>05 36 49 00 00</p>
</div></footer>
</body>
</html>