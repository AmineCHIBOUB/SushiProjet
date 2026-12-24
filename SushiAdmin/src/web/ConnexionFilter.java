package web;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * protege tout le back-office, y compris l API et les fichiers de donnees
 * seules la page de connexion et la feuille de style sont publiques
 */
@WebFilter("/*")
public class ConnexionFilter implements Filter {

	@Override
	public void init(FilterConfig config) throws ServletException {
	}

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		// getServletPath est deja decode et normalise par le serveur
		String chemin = request.getServletPath();
		if (request.getPathInfo() != null) {
			chemin += request.getPathInfo();
		}

		// les fichiers texte ne sont jamais servis directement
		if (chemin.toLowerCase().startsWith("/data")) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		HttpSession session = request.getSession(false);
		boolean connecte = session != null && session.getAttribute(Acces.SESSION) != null;

		if (connecte || "/connexion".equals(chemin) || chemin.startsWith("/assets/")) {
			chain.doFilter(req, res);
		} else if ("/api".equals(chemin)) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.setContentType("application/json");
			response.setCharacterEncoding("UTF-8");
			response.getWriter().print("{\"erreur\":\"connexion requise\"}");
		} else {
			response.sendRedirect(request.getContextPath() + "/connexion");
		}
	}

	@Override
	public void destroy() {
	}
}
