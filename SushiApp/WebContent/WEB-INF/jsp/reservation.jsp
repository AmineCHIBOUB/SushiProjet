<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="Réserver" actif="reserver">
<div class="deux-colonnes">
<form method="post" action="${pageContext.request.contextPath}/reservations">
	<h1>Réserver une table</h1>
	<s:jeton/>
	<div class="deux"><label>Jour <input type="date" name="date" min="${aujourdhui}" max="${dernierJour}" value="<c:out value='${empty param.date ? aujourdhui.plusDays(1) : param.date}'/>" required></label>
	<label>Personnes <input type="number" name="nbPersonnes" min="1" max="12" value="<c:out value='${empty param.nbPersonnes ? 2 : param.nbPersonnes}'/>" required></label></div>
	<fieldset class="heures"><legend>Heure</legend><c:forEach items="${heures}" var="h"><label><input type="radio" name="heure" value="${h}" ${param.heure == h ? 'checked' : ''} required><span>${h}</span></label></c:forEach></fieldset>
	<div class="deux"><label>Votre nom <input name="client" value="<c:out value='${param.client}'/>" maxlength="80" autocomplete="name" required></label>
	<label>Téléphone <input type="tel" name="telephone" value="<c:out value='${param.telephone}'/>" maxlength="20" autocomplete="tel" required></label></div>
	<button class="bouton fort">Demander cette table</button>
</form>
<aside class="infos"><span class="visuel"><s:plat image="https://images.unsplash.com/photo-1534482421-64566f976cfa?auto=format&q=75&w=600&h=450&fit=crop"/></span><h2>Au comptoir ou en salle</h2><p>Le restaurant confirme chaque demande. Vous suivez la réponse dans « Mes commandes ».</p><p><s:icone nom="users"/>Plus de 12 personnes : appelez-nous.</p></aside>
</div>
</s:page>
