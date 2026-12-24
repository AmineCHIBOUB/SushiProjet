package web;

import java.util.Timer;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import metier.Demo;
import metier.FichierUtil;

/** prepare les donnees de demonstration au demarrage du back-office */
@WebListener
public class Demarrage implements ServletContextListener {

	private Timer minuteur;

	@Override
	public void contextInitialized(ServletContextEvent e) {
		FichierUtil.init(e.getServletContext().getRealPath("/"));
		if (Demo.active()) {
			minuteur = Demo.demarrer();
		}
	}

	@Override
	public void contextDestroyed(ServletContextEvent e) {
		if (minuteur != null) {
			minuteur.cancel();
		}
	}
}
