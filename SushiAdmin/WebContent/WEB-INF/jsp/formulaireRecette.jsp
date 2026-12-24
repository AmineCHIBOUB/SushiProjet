<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Recette" actif="recettes">
<div class="titre"><h1>${recette == null ? 'Nouvelle recette' : 'Modifier la recette'}</h1></div>
<form method="post" action="${pageContext.request.contextPath}/recettes" class="bloc saisie">
	<s:jeton action="enregistrer" id="${recette.id}"/>
	<label>Nom <input name="nom" value="<c:out value='${recette.nom}'/>" maxlength="80" required></label>
	<label>Ingrédients, séparés par des virgules <textarea name="ingredients" maxlength="1000" rows="3" required><c:out value="${recette.ingredients}"/></textarea></label>
	<label>Préparation <textarea name="description" maxlength="2000" rows="6" required><c:out value="${recette.description}"/></textarea></label>
	<p class="actions"><button class="bouton fort">Enregistrer</button><a class="bouton" href="${pageContext.request.contextPath}/recettes">Annuler</a></p>
</form>
</s:page>
