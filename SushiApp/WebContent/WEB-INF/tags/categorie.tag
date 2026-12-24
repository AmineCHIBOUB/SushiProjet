<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="valeur" required="true" %>
<c:choose><c:when test="${valeur == 'nigiri'}">Nigiri</c:when><c:when test="${valeur == 'maki'}">Maki</c:when><c:when test="${valeur == 'sashimi'}">Sashimi</c:when><c:when test="${valeur == 'accompagnement'}">À côté</c:when><c:when test="${valeur == 'plateau'}">Plateaux</c:when><c:when test="${valeur == 'dessert'}">Desserts</c:when><c:otherwise><c:out value="${valeur}"/></c:otherwise></c:choose>