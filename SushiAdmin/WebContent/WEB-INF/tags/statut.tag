<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="valeur" required="true" %>
<c:choose>
	<c:when test="${valeur == 'en attente'}"><span class="statut attente">En attente</span></c:when>
	<c:when test="${valeur == 'en preparation'}"><span class="statut cours">En préparation</span></c:when>
	<c:when test="${valeur == 'livree'}"><span class="statut fait">Livrée</span></c:when>
	<c:when test="${valeur == 'confirmee'}"><span class="statut fait">Confirmée</span></c:when>
	<c:when test="${valeur == 'annulee'}"><span class="statut annule">Annulée</span></c:when>
	<c:otherwise><span class="statut"><c:out value="${valeur}"/></span></c:otherwise>
</c:choose>
