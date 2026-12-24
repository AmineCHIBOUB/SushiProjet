package web;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Commande;
import metier.Restaurant;
import metier.Sushi;

/** le menu et la commande, sur une seule page */
@WebServlet({"/sushis", ""})
public class SushiAppServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Map<String, List<Sushi>> menu = new LinkedHashMap<>();
		for (String categorie : Restaurant.CATEGORIES) {
			menu.put(categorie, new ArrayList<>());
		}
		for (Sushi s : Restaurant.sushis().values()) {
			menu.computeIfAbsent(s.getCategorie(), c -> new ArrayList<>()).add(s);
		}
		request.setAttribute("menu", menu);
		request.setAttribute("heures", Restaurant.heuresDuJour());
		request.setAttribute("livraisons", Restaurant.livraisons().values());
		afficher(request, response, "menu");
	}

	/** en cas de refus, le client retrouve tout ce qu il avait saisi */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Map<Integer, Integer> quantites = new HashMap<>();
		try {
			for (Map.Entry<String, String[]> p : request.getParameterMap().entrySet()) {
				if (p.getKey().startsWith("qte_") && !p.getValue()[0].isEmpty()) {
					quantites.put(Restaurant.entier(p.getKey().substring(4)), Restaurant.entier(p.getValue()[0]));
				}
			}
			Commande c = Restaurant.commander(request.getParameter("client"), request.getParameter("adresse"),
					Restaurant.entier(request.getParameter("livraison")), quantites, parametre(request, "heure"), parametre(request, "note"));
			retenir(request, "mesCommandes", c.getCode());
			request.getSession().setAttribute("succes", "Merci ! Votre commande est envoyée en cuisine.");
			response.sendRedirect(request.getContextPath() + "/commandes?code=" + c.getCode());
		} catch (Restaurant.Refus e) {
			request.setAttribute("erreur", e.getMessage());
			request.setAttribute("quantites", quantites);
			doGet(request, response);
		}
	}

	private static String parametre(HttpServletRequest request, String nom) {
		return request.getParameter(nom) == null ? "" : request.getParameter(nom);
	}

	/** codes des commandes ou reservations faites depuis ce navigateur */
	@SuppressWarnings("unchecked")
	static Set<String> codes(HttpServletRequest request, String nom) {
		Object codes = request.getSession().getAttribute(nom);
		return codes == null ? new HashSet<>() : new HashSet<>((Set<String>) codes);
	}

	static void retenir(HttpServletRequest request, String nom, String code) {
		Set<String> codes = codes(request, nom);
		codes.add(code);
		request.getSession().setAttribute(nom, codes);
	}
}
