<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Commander" actif="menu">
<section class="accroche">
	<div>
		<h1>Des sushis roulés quand vous commandez, pas avant.</h1>
		<p>À emporter, livrés à Bordeaux ou servis au comptoir.</p>
		<p class="actions"><a class="bouton fort" href="#carte">Voir la carte</a><a class="bouton clair" href="${pageContext.request.contextPath}/reservations">Réserver une table</a></p>
	</div>
	<img class="photo" src="https://images.unsplash.com/photo-1646196603168-ed92068477c3?auto=format&amp;q=75&amp;w=1100" alt="" fetchpriority="high">
</section>
<form method="post" action="${pageContext.request.contextPath}/sushis" class="commande" id="commande">
	<s:jeton/>
	<div class="carte">
<div class="filtres" id="carte">
	<nav aria-label="Catégories"><c:forEach items="${menu}" var="g"><c:if test="${not empty g.value}"><a href="#${g.key}"><s:categorie valeur="${g.key}"/></a></c:if></c:forEach></nav>
	<label class="recherche"><s:icone nom="search"/><input type="search" id="recherche" placeholder="Saumon, avocat" aria-label="Chercher un plat"></label>
	<label class="puce"><input type="checkbox" id="vegetarien"><s:icone nom="leaf"/>Végétarien</label>
</div>
	<c:forEach items="${menu}" var="g"><c:if test="${not empty g.value}">
		<section id="${g.key}">
			<h2><s:categorie valeur="${g.key}"/></h2>
			<ul class="plats">
			<c:forEach items="${g.value}" var="p">
				<li class="${p.enRupture ? 'rupture' : ''}" data-prix="${p.prix}" data-vegetarien="${p.vegetarien}">
					<button type="button" class="visuel" data-fiche aria-label="Voir le détail : <c:out value='${p.nom}'/>"><s:plat image="${p.image}"/>
						<c:if test="${p.enRupture}"><em>Épuisé</em></c:if><c:if test="${p.stockBas}"><em>Plus que ${p.stock}</em></c:if></button>
					<h3><c:out value="${p.nom}"/><c:if test="${p.vegetarien}"><span class="vege" title="Végétarien"><s:icone nom="leaf"/><span class="masque">Végétarien</span></span></c:if></h3>
					<p><c:out value="${p.description}"/></p>
					<p class="allergenes" hidden><c:out value="${p.allergenes}"/></p>
					<div class="achat"><strong><s:prix valeur="${p.prix}"/></strong>
						<c:if test="${not p.enRupture}"><span class="compteur"><button type="button" data-pas="-1" aria-label="Retirer : <c:out value='${p.nom}'/>"><s:icone nom="minus"/></button><input type="number" name="qte_${p.id}" min="0" max="${p.stock}" value="${empty quantites[p.id] ? 0 : quantites[p.id]}" aria-label="Quantité : <c:out value='${p.nom}'/>"><button type="button" data-pas="1" aria-label="Ajouter : <c:out value='${p.nom}'/>"><s:icone nom="plus"/></button></span></c:if></div>
				</li>
			</c:forEach>
			</ul>
		</section>
	</c:if></c:forEach>
	<p class="vide" id="aucun" hidden>Aucun plat ne correspond. <button type="button" id="effacer">Voir toute la carte</button></p>
	</div>
	<aside class="addition" id="addition">
		<h2>Votre commande</h2>
		<ul id="choix"></ul>
		<p id="vide" class="vide"><s:icone nom="shopping-bag"/>Votre panier est vide.</p>
		<fieldset class="modes"><legend class="masque">Mode de livraison</legend>
			<c:forEach items="${livraisons}" var="l" varStatus="i"><label><input type="radio" name="livraison" value="${l.id}" data-tarif="${l.tarif}" data-type="${l.type}" ${param.livraison == l.id || (empty param.livraison && i.first) ? 'checked' : ''}><span><c:choose><c:when test="${l.type == 'surplace'}"><s:icone nom="utensils"/></c:when><c:when test="${l.type == 'emporte'}"><s:icone nom="shopping-bag"/></c:when><c:otherwise><s:icone nom="bike"/></c:otherwise></c:choose><c:out value="${l.nom}"/></span></label></c:forEach>
		</fieldset>
		<label>Pour quand <select name="heure"><option value="">Dès que possible</option><c:forEach items="${heures}" var="h"><option ${param.heure == h ? 'selected' : ''}>${h}</option></c:forEach></select></label>
		<label>Votre nom <input name="client" value="<c:out value='${param.client}'/>" maxlength="80" autocomplete="name" required></label>
		<label id="adresse">Adresse de livraison <input name="adresse" value="<c:out value='${param.adresse}'/>" maxlength="200" autocomplete="street-address"></label>
		<label>Précision pour la cuisine <input name="note" value="<c:out value='${param.note}'/>" maxlength="300" placeholder="Sans wasabi, baguettes pour deux"></label>
		<dl class="compte"><div id="frais"><dt>Livraison</dt><dd></dd></div><div class="total"><dt>Total</dt><dd id="total"></dd></div></dl>
		<button class="bouton fort">Commander</button>
		<p class="note">Paiement au restaurant ou à la livraison.</p>
	</aside>
</form>
<a class="barre" href="#addition" id="barre" hidden><s:icone nom="shopping-bag"/>Voir la commande <strong></strong></a>
<dialog id="fiche" aria-labelledby="fiche-nom"><button type="button" class="icone fermer" aria-label="Fermer" data-fermer><s:icone nom="x"/></button><div class="visuel"></div><h2 id="fiche-nom"></h2><p class="texte"></p><p class="contient"><s:icone nom="triangle-alert"/><span></span></p><div class="achat"><strong></strong><button type="button" class="bouton fort" data-ajouter>Ajouter</button></div></dialog>
</s:page>
