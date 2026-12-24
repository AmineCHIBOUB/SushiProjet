<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<c:set var="titre" value="Connexion"/>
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
<body class="connexion">
<main><section>
	<p class="marque"><svg viewBox="0 0 32 32" aria-hidden="true"><rect width="32" height="32" rx="9" fill="#D93B21"/><circle cx="16" cy="16" r="9.5" fill="#fff"/><circle cx="16" cy="16" r="4.6" fill="#D93B21"/></svg>Tapis Rond</p>
	<div>
	<h1>Espace restaurant</h1>
	<c:if test="${not empty erreur}"><p class="message ko" role="alert"><s:icone nom="triangle-alert"/><c:out value="${erreur}"/></p></c:if>
	<c:if test="${demo}"><p>Version de démonstration, avec des clients et des commandes inventés.</p><form method="post" action="${pageContext.request.contextPath}/connexion"><s:jeton action="demo"/><button class="bouton fort">Entrer dans la démonstration<s:icone nom="arrow-right"/></button></form></c:if>
	<c:if test="${not demo}"><form method="post" action="${pageContext.request.contextPath}/connexion"><s:jeton/>
		<label>Utilisateur <input name="utilisateur" autocomplete="username" required></label>
		<label>Mot de passe <input type="password" name="motDePasse" autocomplete="current-password" required></label>
		<button class="bouton fort">Se connecter</button></form></c:if>
	</div>
	<p><a href="/">Aller sur le site client</a></p>
</section>
<section class="vitrine" aria-hidden="true"><h2>Du panier du client au passe de la cuisine.</h2></section></main>
</body>
</html>
