<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Plat" actif="sushis">
<div class="titre"><h1>${sushi == null ? 'Nouveau plat' : 'Modifier le plat'}</h1></div>
<form method="post" action="${pageContext.request.contextPath}/sushis" class="bloc saisie">
	<s:jeton action="enregistrer" id="${sushi.id}"/>
	<label>Nom <input name="nom" value="<c:out value='${sushi.nom}'/>" maxlength="80" required></label>
	<label>Description <textarea name="description" maxlength="300" rows="3" required><c:out value="${sushi.description}"/></textarea></label>
	<div class="deux"><label>Prix TTC en euros <input name="prix" inputmode="decimal" value="${sushi.prix}" required></label>
	<label>Catégorie <select name="categorie"><c:forEach items="${categories}" var="k"><option value="${k}" ${sushi.categorie == k ? 'selected' : ''}><s:categorie valeur="${k}"/></option></c:forEach></select></label></div>
	<label>Allergènes, séparés par des virgules <input name="allergenes" maxlength="200" value="<c:out value='${sushi.allergenes}'/>"></label>
	<label>Adresse https de la photo <input name="image" id="image" type="url" value="<c:out value='${sushi.image}'/>"></label>
	<span class="visuel apercu"><s:plat image="${sushi.image}"/></span>
	<label class="case"><input type="checkbox" name="vegetarien" value="oui" ${sushi.vegetarien ? 'checked' : ''}>Plat végétarien</label>
	<p class="actions"><button class="bouton fort">Enregistrer</button><a class="bouton" href="${pageContext.request.contextPath}/sushis">Annuler</a></p>
</form>
</s:page>
