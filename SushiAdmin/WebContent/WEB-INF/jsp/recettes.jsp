<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Recettes" actif="recettes">
<div class="titre"><div><h1>Recettes</h1><p>Les fiches de la cuisine</p></div><a class="bouton fort" href="${pageContext.request.contextPath}/recettes?action=formulaire"><s:icone nom="plus"/>Ajouter une recette</a></div>
<div class="recettes"><c:forEach items="${recettes}" var="r"><article class="bloc"><h2><c:out value="${r.nom}"/></h2><ul class="ingredients"><c:forTokens items="${r.ingredients}" delims="," var="i"><li><c:out value="${i}"/></li></c:forTokens></ul><p><c:out value="${r.description}"/></p>
<form method="post" action="${pageContext.request.contextPath}/recettes"><a class="bouton" href="${pageContext.request.contextPath}/recettes?action=formulaire&amp;id=${r.id}"><s:icone nom="pencil"/>Modifier</a><s:jeton action="supprimer" id="${r.id}"/><button class="icone" aria-label="Supprimer : <c:out value='${r.nom}'/>" data-confirmer="Supprimer la recette « <c:out value='${r.nom}'/> » ?" data-bouton="Supprimer"><s:icone nom="trash-2"/></button></form></article></c:forEach></div>
</s:page>
