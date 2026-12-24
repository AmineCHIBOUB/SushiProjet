package web;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Restaurant;

/** le menu et ses stocks */
@WebServlet("/sushis")
public class SushiAdminServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("sushis", Restaurant.sushis().values());
		request.setAttribute("categories", Restaurant.CATEGORIES);
		boolean formulaire = "formulaire".equals(request.getParameter("action"));
		if (formulaire) {
			request.setAttribute("sushi", Restaurant.sushis().get(id(request)));
		}
		afficher(request, response, formulaire ? "formulaireSushi" : "sushis");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		switch (String.valueOf(request.getParameter("action"))) {
		case "supprimer":
			agir(request, response, () -> Restaurant.supprimerSushi(id(request)), "Plat supprimé. Les anciennes factures le gardent.", "/sushis");
			break;
		case "reapprovisionner":
			agir(request, response, () -> Restaurant.approvisionner(id(request), Restaurant.entier(request.getParameter("quantite"))), "Stock mis à jour.", "/sushis");
			break;
		case "seuil":
			agir(request, response, () -> Restaurant.changerSeuil(id(request), Restaurant.entier(request.getParameter("seuil"))), "Seuil d'alerte mis à jour.", "/sushis");
			break;
		default:
			agir(request, response, () -> Restaurant.enregistrerSushi(id(request), request.getParameter("nom"), request.getParameter("description"),
					Restaurant.decimal(request.getParameter("prix")), request.getParameter("categorie"), request.getParameter("image"),
					request.getParameter("allergenes"), request.getParameter("vegetarien") != null), "Plat enregistré.", "/sushis");
		}
	}
}
