package web;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Commande;
import metier.Reservation;
import metier.Restaurant;
import metier.Statistiques;

/** chiffre d affaires, ventes et alertes de stock */
@WebServlet({"/tableau-de-bord", ""})
public class TableauDeBordServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		LocalDate aujourdhui = LocalDate.now(Restaurant.ZONE);
		Collection<Commande> commandes = Restaurant.commandes().values();
		Map<LocalDate, Double> jours = new LinkedHashMap<>();
		for (int i = 13; i >= 0; i--) {
			jours.put(aujourdhui.minusDays(i), 0.0);
		}
		for (Commande c : commandes) {
			if (!c.isAnnulee() && !c.getJour().isEmpty()) {
				jours.computeIfPresent(LocalDate.parse(c.getJour()), (j, total) -> total + c.getTotal());
			}
		}
		// sept derniers jours, compares aux sept precedents
		List<Double> ventes = new ArrayList<>(jours.values());
		request.setAttribute("semaine", ventes.subList(7, 14).stream().mapToDouble(Double::doubleValue).sum());
		request.setAttribute("precedente", ventes.subList(0, 7).stream().mapToDouble(Double::doubleValue).sum());
		request.setAttribute("enCours", commandes.stream().filter(c -> c.getStatut().startsWith("en ")).count());
		request.setAttribute("jours", jours);
		request.setAttribute("stats", new Statistiques(commandes, Restaurant.sushis().values(), aujourdhui.toString()));
		List<Reservation> tables = Restaurant.reservations().values().stream()
				.filter(r -> aujourdhui.toString().equals(r.getDate()) && !"annulee".equals(r.getStatut()))
				.sorted(Comparator.comparing(Reservation::getHeure)).collect(Collectors.toList());
		request.setAttribute("tables", tables);
		request.setAttribute("couverts", tables.stream().mapToInt(Reservation::getNbPersonnes).sum());
		afficher(request, response, "tableauDeBord");
	}
}
