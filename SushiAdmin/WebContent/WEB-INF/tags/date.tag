<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="valeur" required="true" %>
<c:choose>
	<c:when test="${valeur.length() > 10}"><fmt:parseDate var="d" value="${valeur}" pattern="yyyy-MM-dd HH:mm"/><fmt:formatDate value="${d}" pattern="d MMMM yyyy, HH:mm"/></c:when>
	<c:when test="${not empty valeur}"><fmt:parseDate var="d" value="${valeur}" pattern="yyyy-MM-dd"/><fmt:formatDate value="${d}" pattern="EEEE d MMMM"/></c:when>
</c:choose>
