<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="image" required="true" %>
<c:if test="${image.startsWith('https://')}"><img class="plat" src="<c:out value='${image}'/>" alt="" loading="lazy" decoding="async" width="600" height="450"></c:if>