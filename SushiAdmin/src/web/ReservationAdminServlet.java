package web;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Reservation;
import metier.Restaurant;

/** reservations de table */
@WebServlet("/reservations")
public class ReservationAdminServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String aujourdhui = LocalDate.now(Restaurant.ZONE).toString();
		boolean passees = "passees".equals(request.getParameter("vue"));
		List<Reservation> liste = new ArrayList<>(Restaurant.reservations().values());
		liste.removeIf(r -> (r.getDate().compareTo(aujourdhui) < 0) != passees);
		liste.sort(Comparator.comparing(Reservation::getDate).thenComparing(Reservation::getHeure));
		request.setAttribute("reservations", liste);
		afficher(request, response, "reservations");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		agir(request, response, () -> Restaurant.changerStatutReservation(id(request), request.getParameter("statut")), "Réservation mise à jour.", "/reservations");
	}
}
