<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="action" required="false" %>
<%@ attribute name="id" required="false" %>
<input type="hidden" name="jeton" value="${jeton}"><c:if test="${not empty action}"><input type="hidden" name="action" value="${action}"></c:if><c:if test="${not empty id}"><input type="hidden" name="id" value="${id}"></c:if>
