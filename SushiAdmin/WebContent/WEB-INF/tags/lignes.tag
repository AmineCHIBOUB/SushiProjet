<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="commande" required="true" type="java.lang.Object" %>
<table class="lignes">
	<thead><tr><th>Plat</th><th class="n">Quantité</th><th class="n">Prix</th><th class="n">Total</th></tr></thead>
	<tbody>
	<c:forEach items="${commande.lignes}" var="l">
		<tr><td><c:out value="${l.nom}"/></td><td class="n">${l.quantite}</td><td class="n"><s:prix valeur="${l.prix}"/></td><td class="n"><s:prix valeur="${l.sousTotal}"/></td></tr>
	</c:forEach>
	<c:if test="${commande.livraison != null}"><tr><td colspan="3"><c:out value="${commande.livraison.nom}"/></td><td class="n"><s:prix valeur="${commande.fraisLivraison}"/></td></tr></c:if>
	</tbody>
</table>
