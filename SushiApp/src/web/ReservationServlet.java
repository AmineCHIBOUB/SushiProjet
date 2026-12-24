package web;

import java.io.IOException;
import java.time.LocalDate;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Reservation;
import metier.Restaurant;

/** reservation d une table */
@WebServlet("/reservations")
public class ReservationServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		LocalDate jour = LocalDate.now(Restaurant.ZONE);
		request.setAttribute("aujourdhui", jour);
		request.setAttribute("dernierJour", jour.plusMonths(3));
		request.setAttribute("heures", Restaurant.HEURES);
		afficher(request, response, "reservation");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			Reservation r = Restaurant.reserver(request.getParameter("client"), request.getParameter("telephone"),
					request.getParameter("date"), request.getParameter("heure"), Restaurant.entier(request.getParameter("nbPersonnes")));
			SushiAppServlet.retenir(request, "mesReservations", r.getCode());
			request.getSession().setAttribute("succes", "Votre demande est envoyée. Le restaurant la confirmera bientôt.");
			response.sendRedirect(request.getContextPath() + "/commandes");
		} catch (Restaurant.Refus e) {
			request.setAttribute("erreur", e.getMessage());
			doGet(request, response);
		}
	}
}
