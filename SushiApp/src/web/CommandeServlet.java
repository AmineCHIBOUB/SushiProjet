package web;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Commande;
import metier.Reservation;
import metier.Restaurant;

/** suivi : un client ne voit que ce qu il a commande dans ce navigateur, ou ce dont il donne le code */
@WebServlet("/commandes")
public class CommandeServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String code = request.getParameter("code") == null ? "" : request.getParameter("code").trim().toUpperCase();
		if (!code.isEmpty()) {
			for (Commande c : Restaurant.commandes().values()) {
				if (code.equals(c.getCode())) {
					SushiAppServlet.retenir(request, "mesCommandes", code);
					request.setAttribute("commande", c);
					afficher(request, response, "facture".equals(request.getParameter("action")) ? "facture" : "detailCommande");
					return;
				}
			}
			if (Restaurant.reservations().values().stream().anyMatch(r -> code.equals(r.getCode()))) {
				SushiAppServlet.retenir(request, "mesReservations", code);
			} else {
				request.setAttribute("erreur", "Aucune commande ni réservation avec ce code.");
			}
		}
		Set<String> commandes = SushiAppServlet.codes(request, "mesCommandes");
		Set<String> reservations = SushiAppServlet.codes(request, "mesReservations");
		List<Commande> mesCommandes = Restaurant.commandes().values().stream().filter(c -> commandes.contains(c.getCode()))
				.sorted((a, b) -> b.getId() - a.getId()).collect(Collectors.toList());
		List<Reservation> mesReservations = Restaurant.reservations().values().stream().filter(r -> reservations.contains(r.getCode())).collect(Collectors.toList());
		request.setAttribute("commandes", mesCommandes);
		request.setAttribute("reservations", mesReservations);
		afficher(request, response, "suivi");
	}
}
