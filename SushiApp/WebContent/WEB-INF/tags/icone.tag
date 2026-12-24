<%@ tag pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<%@ attribute name="nom" required="true" %>
<svg class="ico" aria-hidden="true"><use href="${pageContext.request.contextPath}/assets/icones.svg#${nom}"/></svg>