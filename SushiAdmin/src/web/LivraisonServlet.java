package web;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import metier.Restaurant;

/** tarifs des modes de livraison */
@WebServlet("/livraisons")
public class LivraisonServlet extends Page {

	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("livraisons", Restaurant.livraisons().values());
		afficher(request, response, "livraisons");
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		agir(request, response, () -> Restaurant.changerTarif(id(request), Restaurant.decimal(request.getParameter("tarif"))), "Tarif enregistré.", "/livraisons");
	}
}
