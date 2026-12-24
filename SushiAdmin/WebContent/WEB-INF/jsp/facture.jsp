<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags" %>
<s:page titre="${commande.numeroFacture}" actif="historique">
<p class="sans-impression"><button type="button" class="bouton" data-imprimer><s:icone nom="printer"/>Imprimer ou enregistrer en PDF</button></p>
<s:facture commande="${commande}"/>
</s:page>
