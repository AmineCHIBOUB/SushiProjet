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
<body class="admin">
<aside class="lateral">
	<a class="marque" href="${pageContext.request.contextPath}/tableau-de-bord"><svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#D93B21"/><circle cx="16" cy="16" r="9.5" fill="#fff"/><circle cx="16" cy="16" r="4.6" fill="#D93B21"/></svg>Tapis Rond</a>
	<nav aria-label="Menu principal">
		<a href="${pageContext.request.contextPath}/tableau-de-bord"${actif == 'bord' ? ' aria-current="page"' : ''}><s:icone nom="layout-dashboard"/><span>Tableau de bord</span></a>
		<a href="${pageContext.request.contextPath}/commandes"${actif == 'commandes' ? ' aria-current="page"' : ''}><s:icone nom="chef-hat"/><span>Cuisine</span></a>
		<a href="${pageContext.request.contextPath}/commandes?vue=historique"${actif == 'historique' ? ' aria-current="page"' : ''}><s:icone nom="receipt-text"/><span>Commandes</span></a>
		<a href="${pageContext.request.contextPath}/reservations"${actif == 'reservations' ? ' aria-current="page"' : ''}><s:icone nom="calendar-days"/><span>Réservations</span></a>
		<a href="${pageContext.request.contextPath}/sushis"${actif == 'sushis' ? ' aria-current="page"' : ''}><s:icone nom="utensils"/><span>Menu et stocks</span></a>
		<a href="${pageContext.request.contextPath}/recettes"${actif == 'recettes' ? ' aria-current="page"' : ''}><s:icone nom="book-open"/><span>Recettes</span></a>
		<a href="${pageContext.request.contextPath}/livraisons"${actif == 'livraisons' ? ' aria-current="page"' : ''}><s:icone nom="bike"/><span>Livraison</span></a>
	</nav>
	<div class="pied-lateral">
		<a href="/"><s:icone nom="store"/><span>Voir le site client</span></a>
		<button type="button" data-theme-bascule><s:icone nom="moon"/><span>Changer le thème</span></button>
		<form method="post" action="${pageContext.request.contextPath}/connexion"><s:jeton action="deconnexion"/><button><s:icone nom="log-out"/><span>Se déconnecter</span></button></form>
	</div>
</aside>
<main>
	<c:if test="${demo}"><p class="demo">Démonstration : les données sont remises à zéro régulièrement.</p></c:if>
	<c:if test="${not empty succes}"><p class="message ok" role="status"><s:icone nom="circle-check"/><c:out value="${succes}"/></p></c:if>
	<c:if test="${not empty erreur}"><p class="message ko" role="alert"><s:icone nom="triangle-alert"/><c:out value="${erreur}"/></p></c:if>
	<jsp:doBody/>
</main>
</body>
</html>