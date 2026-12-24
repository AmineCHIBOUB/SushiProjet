<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Menu et stocks" actif="sushis">
<div class="titre"><div><h1>Menu et stocks</h1><p>${sushis.size()} plats à la carte</p></div><a class="bouton fort" href="${pageContext.request.contextPath}/sushis?action=formulaire"><s:icone nom="plus"/>Ajouter un plat</a></div>
<div class="outils"><label class="recherche"><s:icone nom="search"/><input type="search" data-filtre="stocks" placeholder="Nom ou catégorie" aria-label="Chercher un plat"></label></div>
<section class="bloc plein"><div class="deroule"><table id="stocks"><thead><tr><th>Plat</th><th class="n">Prix</th><th>Stock</th><th>Entrée de stock</th><th>Alerte sous</th><th></th></tr></thead><tbody>
<c:forEach items="${sushis}" var="p"><tr>
	<td><span class="produit"><span class="visuel"><s:plat image="${p.image}"/></span><span><a href="${pageContext.request.contextPath}/sushis?action=formulaire&amp;id=${p.id}"><c:out value="${p.nom}"/></a><small><s:categorie valeur="${p.categorie}"/></small></span></span></td><td class="n"><s:prix valeur="${p.prix}"/></td>
	<td class="quantite"><em class="pastille ${p.enRupture ? 'rouge' : p.stockBas ? 'ambre' : 'verte'}">${p.stock}</em></td>
	<td><form method="post" action="${pageContext.request.contextPath}/sushis" class="petit"><s:jeton action="reapprovisionner" id="${p.id}"/><input type="number" name="quantite" min="1" max="10000" value="10" aria-label="Quantité reçue"><button class="bouton">Ajouter</button></form></td>
	<td><form method="post" action="${pageContext.request.contextPath}/sushis" class="petit"><s:jeton action="seuil" id="${p.id}"/><input type="number" name="seuil" min="0" max="10000" value="${p.seuilAlerte}" aria-label="Seuil d’alerte"><button class="bouton">Changer</button></form></td>
	<td class="n"><form method="post" action="${pageContext.request.contextPath}/sushis"><s:jeton action="supprimer" id="${p.id}"/><button class="icone" aria-label="Supprimer : <c:out value='${p.nom}'/>" data-confirmer="Retirer « <c:out value='${p.nom}'/> » du menu ?" data-bouton="Retirer du menu"><s:icone nom="trash-2"/></button></form></td>
</tr></c:forEach>
</tbody></table></div><p class="vide" hidden>Aucun plat ne correspond.</p></section>
</s:page>
