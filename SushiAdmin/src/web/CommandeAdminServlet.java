package web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Commande;
import metier.Restaurant;

/** commandes des clients : suivi, facture et export */
@WebServlet("/commandes")
public class CommandeAdminServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		List<Commande> commandes = new ArrayList<>(Restaurant.commandes().values());
		commandes.sort((a, b) -> b.getId() - a.getId());
		String action = request.getParameter("action");
		if ("export".equals(action)) {
			exporter(response, commandes);
			return;
		}
		String id = request.getParameter("id");
		if (id != null) {
			commandes.removeIf(c -> !String.valueOf(c.getId()).equals(id));
			if (commandes.isEmpty()) {
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
				return;
			}
			request.setAttribute("commande", commandes.get(0));
			afficher(request, response, "facture".equals(action) ? "facture" : "detailCommande");
			return;
		}
		request.setAttribute("commandes", commandes);
		afficher(request, response, "commandes");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		agir(request, response, () -> Restaurant.changerStatutCommande(id(request), request.getParameter("statut")), "Commande mise à jour.", "/commandes");
	}

	private static void exporter(HttpServletResponse response, List<Commande> commandes) throws IOException {
		response.setContentType("text/csv; charset=UTF-8");
		response.setHeader("Content-Disposition", "attachment; filename=\"commandes.csv\"");
		PrintWriter out = response.getWriter();
		// marque UTF-8 pour qu Excel reconnaisse les accents
		out.write('\uFEFF');
		out.println("Facture;Date;Client;Adresse;Livraison;Articles;Total HT;TVA;Total TTC;Statut");
		for (Commande c : commandes) {
			out.println(String.join(";", c.getNumeroFacture(), c.getDate(), csv(c.getClient()), csv(c.getAdresse()),
					c.getLivraison() != null ? csv(c.getLivraison().getNom()) : "", String.valueOf(c.getNombreArticles()),
					montant(c.getTotalHT()), montant(c.getMontantTVA()), montant(c.getTotal()), c.getStatut()));
		}
	}

	private static String montant(double valeur) {
		return String.format(Locale.FRANCE, "%.2f", valeur);
	}

	// une cellule qui commence comme une formule serait executee par Excel
	private static String csv(String valeur) {
		return "\"" + (valeur.matches("[=+\\-@].*") ? "'" : "") + valeur.replace("\"", "\"\"") + "\"";
	}
}
