package service;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Commande;
import metier.FichierUtil;
import metier.Livraison;
import metier.Recette;
import metier.Restaurant;
import metier.Sushi;

/**
 * API de lecture au format JSON : /api?ressource=sushis, puis &id=1 pour un seul element
 * les modifications passent par le back-office, qui applique toutes les regles
 */
@WebServlet("/api")
public class ApiAdminServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	@Override
	public void init() {
		FichierUtil.init(getServletContext().getRealPath("/"));
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.setHeader("Cache-Control", "no-store");
		String json = rendre(String.valueOf(request.getParameter("ressource")), request.getParameter("id"));
		if (json == null) {
			response.setStatus(HttpServletResponse.SC_NOT_FOUND);
			json = "{\"erreur\":\"ressource inconnue\"}";
		}
		response.getWriter().print(json);
	}

	private static String rendre(String ressource, String id) {
		switch (ressource) {
		case "sushis":
			return rendre(Restaurant.sushis(), id, ApiAdminServlet::sushi);
		case "recettes":
			return rendre(Restaurant.recettes(), id, ApiAdminServlet::recette);
		case "livraisons":
			return rendre(Restaurant.livraisons(), id, ApiAdminServlet::livraison);
		case "commandes":
			return rendre(Restaurant.commandes(), id, ApiAdminServlet::commande);
		default:
			return null;
		}
	}

	private static <T> String rendre(Map<Integer, T> elements, String id, Function<T, String> enJson) {
		if (id == null) {
			return liste(elements.values(), enJson);
		}
		return elements.entrySet().stream().filter(e -> String.valueOf(e.getKey()).equals(id)).map(e -> enJson.apply(e.getValue())).findFirst().orElse(null);
	}

	private static <T> String liste(Collection<T> elements, Function<T, String> enJson) {
		return elements.stream().map(enJson).collect(Collectors.joining(",", "[", "]"));
	}

	private static String sushi(Sushi s) {
		return "{\"id\":" + s.getId() + ",\"nom\":" + texte(s.getNom()) + ",\"description\":" + texte(s.getDescription()) + ",\"prix\":" + s.getPrix()
				+ ",\"categorie\":" + texte(s.getCategorie()) + ",\"image\":" + texte(s.getImage()) + ",\"stock\":" + s.getStock() + "}";
	}

	private static String recette(Recette r) {
		return "{\"id\":" + r.getId() + ",\"nom\":" + texte(r.getNom()) + ",\"ingredients\":" + texte(r.getIngredients()) + ",\"description\":" + texte(r.getDescription()) + "}";
	}

	private static String livraison(Livraison l) {
		return "{\"id\":" + l.getId() + ",\"nom\":" + texte(l.getNom()) + ",\"tarif\":" + l.getTarif() + "}";
	}

	private static String commande(Commande c) {
		return "{\"id\":" + c.getId() + ",\"client\":" + texte(c.getClient()) + ",\"adresse\":" + texte(c.getAdresse()) + ",\"statut\":" + texte(c.getStatut())
				+ ",\"date\":" + texte(c.getDate()) + ",\"total\":" + c.getTotal() + ",\"lignes\":"
				+ liste(c.getLignes(), l -> "{\"sushi\":" + texte(l.getNom()) + ",\"quantite\":" + l.getQuantite() + ",\"sousTotal\":" + l.getSousTotal() + "}") + "}";
	}

	static String texte(String valeur) {
		StringBuilder sb = new StringBuilder("\"");
		for (char c : (valeur == null ? "" : valeur).toCharArray()) {
			if (c == '"' || c == '\\') {
				sb.append('\\').append(c);
			} else if (c < 0x20) {
				sb.append(' ');
			} else {
				sb.append(c);
			}
		}
		return sb.append('"').toString();
	}
}
