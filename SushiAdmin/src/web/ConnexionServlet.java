package web;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import metier.Demo;

/** connexion et deconnexion du back-office */
@WebServlet("/connexion")
public class ConnexionServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		if (!Demo.active() && !Acces.estConfigure()) {
			request.setAttribute("erreur", "Identifiants non configurés sur le serveur (voir le README)");
		}
		afficher(request, response, "connexion");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession();
		if ("deconnexion".equals(request.getParameter("action"))) {
			session.invalidate();
			response.sendRedirect(request.getContextPath() + "/connexion");
			return;
		}
		boolean demo = Demo.active() && "demo".equals(request.getParameter("action"));
		if (demo || Acces.verifier(request.getParameter("utilisateur"), request.getParameter("motDePasse"))) {
			// nouvel identifiant de session apres la connexion (fixation de session)
			request.changeSessionId();
			session.setAttribute(Acces.SESSION, Boolean.TRUE);
			session.setMaxInactiveInterval(30 * 60);
			response.sendRedirect(request.getContextPath() + "/tableau-de-bord");
			return;
		}
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		request.setAttribute("erreur", "Identifiants incorrects");
		afficher(request, response, "connexion");
	}
}
