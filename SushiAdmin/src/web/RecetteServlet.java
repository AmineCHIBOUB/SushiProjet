package web;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Restaurant;

/** fiches recettes de la cuisine */
@WebServlet("/recettes")
public class RecetteServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("recettes", Restaurant.recettes().values());
		boolean formulaire = "formulaire".equals(request.getParameter("action"));
		if (formulaire) {
			request.setAttribute("recette", Restaurant.recettes().get(id(request)));
		}
		afficher(request, response, formulaire ? "formulaireRecette" : "recettes");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		if ("supprimer".equals(request.getParameter("action"))) {
			agir(request, response, () -> Restaurant.supprimerRecette(id(request)), "Recette supprimée.", "/recettes");
		} else {
			agir(request, response, () -> Restaurant.enregistrerRecette(id(request), request.getParameter("nom"),
					request.getParameter("ingredients"), request.getParameter("description")), "Recette enregistrée.", "/recettes");
		}
	}
}
