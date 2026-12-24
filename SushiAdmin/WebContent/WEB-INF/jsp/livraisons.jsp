<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Livraison" actif="livraisons">
<div class="titre"><div><h1>Tarifs de livraison</h1><p>Un nouveau tarif s’applique aux prochaines commandes, pas à celles déjà passées.</p></div></div>
<c:forEach items="${livraisons}" var="l"><div class="bande"><s:icone nom="${l.type == 'surplace' ? 'utensils' : l.type == 'emporte' ? 'shopping-bag' : 'bike'}"/><span><strong><c:out value="${l.nom}"/></strong></span><form method="post" action="${pageContext.request.contextPath}/livraisons" class="petit"><s:jeton id="${l.id}"/><input name="tarif" inputmode="decimal" value="${l.tarif}" aria-label="Tarif en euros : <c:out value='${l.nom}'/>">€ <button class="bouton">Changer</button></form></div></c:forEach>
</s:page>
