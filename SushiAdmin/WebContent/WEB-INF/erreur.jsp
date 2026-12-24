<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<c:set var="code" value="${requestScope['javax.servlet.error.status_code']}"/>
<s:page titre="Erreur">
<h1>${code == 404 ? 'Cette page n’existe pas' : code == 403 ? 'Ce formulaire a expiré' : 'Un problème est survenu'}</h1>
<p>${code == 404 ? 'L’adresse a peut-être changé.' : code == 403 ? 'Revenez à la page précédente, rechargez-la puis recommencez.' : code == 400 ? 'La demande est illisible.' : 'L’action n’a pas été enregistrée. Réessayez dans un instant.'}</p>
<p><a class="bouton" href="${pageContext.request.contextPath}/">Revenir à l’accueil</a></p>
</s:page>
