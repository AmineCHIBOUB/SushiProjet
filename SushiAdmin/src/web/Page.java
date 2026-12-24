package web;

import java.io.IOException;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Objects;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import metier.Demo;
import metier.FichierUtil;
import metier.Restaurant;

/**
 * base commune des servlets : encodage, jeton de formulaire, messages et erreurs
 */
public abstract class Page extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private static final SecureRandom HASARD = new SecureRandom();

	@Override
	public void init() throws ServletException {
		FichierUtil.init(getServletContext().getRealPath("/"));
	}

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		response.setHeader("X-Content-Type-Options", "nosniff");
		response.setHeader("X-Frame-Options", "DENY");
		response.setHeader("Referrer-Policy", "same-origin");
		response.setHeader("Cache-Control", "no-store");
		HttpSession session = request.getSession();
		if (session.getAttribute("jeton") == null) {
			session.setAttribute("jeton", new BigInteger(130, HASARD).toString(32));
		}
		// un autre site ne connait pas le jeton : il ne peut pas envoyer de formulaire a notre place
		if ("POST".equals(request.getMethod()) && !Objects.equals(session.getAttribute("jeton"), request.getParameter("jeton"))) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulaire expiré : rechargez la page.");
			return;
		}
		request.setAttribute("demo", Demo.active());
		try {
			super.service(request, response);
		} catch (Restaurant.Refus e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
		}
	}

	protected void afficher(HttpServletRequest request, HttpServletResponse response, String vue) throws ServletException, IOException {
		HttpSession session = request.getSession();
		for (String nom : new String[] {"succes", "erreur"}) {
			if (session.getAttribute(nom) != null) {
				request.setAttribute(nom, session.getAttribute(nom));
				session.removeAttribute(nom);
			}
		}
		request.getRequestDispatcher("/WEB-INF/jsp/" + vue + ".jsp").forward(request, response);
	}

	/** execute une action puis redirige : recharger la page ne la repete pas */
	protected void agir(HttpServletRequest request, HttpServletResponse response, Runnable action, String succes, String retour) throws IOException {
		try {
			action.run();
			request.getSession().setAttribute("succes", succes);
		} catch (Restaurant.Refus e) {
			request.getSession().setAttribute("erreur", e.getMessage());
		}
		response.sendRedirect(request.getContextPath() + retour);
	}

	/** vide pour une creation */
	protected static Integer id(HttpServletRequest request) {
		String id = request.getParameter("id");
		return id == null || id.isEmpty() ? null : Integer.valueOf(Restaurant.entier(id));
	}
}
