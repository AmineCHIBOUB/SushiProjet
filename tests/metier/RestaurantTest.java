package metier;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** tests sans bibliotheque : java -cp build/tests metier.RestaurantTest */
public class RestaurantTest {

	private static int reussis;
	private static Path dossier;

	public static void main(String[] args) throws Exception {
		commandeEtStock();
		annulation();
		factureFigee();
		saisiesHostiles();
		commandesSimultanees();
		reservations();
		anciensFichiers();
		ligneIllisible();
		demo();
		System.out.println(reussis + " vérifications réussies");
	}

	private static void preparer() throws Exception {
		dossier = Files.createTempDirectory("sushi");
		FichierUtil.utiliser(dossier);
		ecrire("sushis.txt", "1;Nigiri;Saumon;8.5;nigiri;nigiri-saumon;10;5", "2;Maki;Thon;12.0;maki;;3;5");
		ecrire("livraisons.txt", "1;Sur place;0.0;surplace", "3;Livraison;5.0;domicile");
	}

	private static void ecrire(String nom, String... lignes) throws Exception {
		Files.write(dossier.resolve(nom), String.join("\n", lignes).getBytes(StandardCharsets.UTF_8));
	}

	private static Map<Integer, Integer> panier(int id, int quantite) {
		return Collections.singletonMap(id, quantite);
	}

	private static void commandeEtStock() throws Exception {
		preparer();
		Commande c = Restaurant.commander("Léa", "3 rue du Test", 3, panier(1, 4), "", "");
		egal(39.0, c.getTotal(), "total avec livraison");
		egal(6, Restaurant.sushis().get(1).getStock(), "stock sorti");
		egal(10, c.getCode().length(), "code de suivi");
		egal("Léa", Restaurant.commandes().get(c.getId()).getClient(), "accents conserves");
		refuse(() -> Restaurant.commander("Léa", "", 1, panier(1, 7), "", ""), "stock insuffisant");
		refuse(() -> Restaurant.commander("Léa", "", 1, panier(1, -2), "", ""), "quantite negative");
		refuse(() -> Restaurant.commander("Léa", " ", 3, panier(1, 1), "", ""), "adresse manquante");
		refuse(() -> Restaurant.commander("Léa", "", 9, panier(1, 1), "", ""), "livraison inconnue");
		refuse(() -> Restaurant.commander("Léa", "", 1, panier(1, 1), "03:00", ""), "heure hors service");
		egal(6, Restaurant.sushis().get(1).getStock(), "refus sans effet sur le stock");
		int id = Restaurant.commander("Léa", "", 1, panier(1, 1), "", "Sans wasabi; merci").getId();
		egal("Sans wasabi, merci", Restaurant.commandes().get(id).getNote(), "precision pour la cuisine");
	}

	private static void annulation() throws Exception {
		preparer();
		int id = Restaurant.commander("Léa", "", 1, panier(1, 4), "", "").getId();
		refuse(() -> Restaurant.changerStatutCommande(id, "offerte"), "statut inconnu");
		Restaurant.changerStatutCommande(id, "annulee");
		egal(10, Restaurant.sushis().get(1).getStock(), "stock rendu");
		refuse(() -> Restaurant.changerStatutCommande(id, "annulee"), "double annulation");
		refuse(() -> Restaurant.changerStatutCommande(id, "en attente"), "commande annulee close");
		egal(10, Restaurant.sushis().get(1).getStock(), "stock rendu une seule fois");
	}

	private static void factureFigee() throws Exception {
		preparer();
		int id = Restaurant.commander("Léa", "1 rue A", 3, panier(1, 2), "", "").getId();
		Restaurant.enregistrerSushi(1, "Nigiri royal", "Saumon", 20, "nigiri", "", "poisson", false);
		Restaurant.changerTarif(3, 9);
		egal(22.0, Restaurant.commandes().get(id).getTotal(), "prix fige");
		Restaurant.supprimerSushi(1);
		Restaurant.changerStatutCommande(id, "en preparation");
		egal(22.0, Restaurant.commandes().get(id).getTotal(), "facture intacte apres suppression du plat");
		egal("Nigiri", Restaurant.commandes().get(id).getLignes().get(0).getNom(), "nom fige");
	}

	private static void saisiesHostiles() throws Exception {
		preparer();
		Restaurant.commander("Eve;0;livree\n99;Faux;x;livree;1;1:1", "", 1, panier(1, 1), "", "");
		egal(1, Restaurant.commandes().size(), "une ligne reste une ligne");
		Restaurant.enregistrerSushi(2, "Maki; thon, avocat", "a:b", 12, "maki", "", "poisson", false);
		int id = Restaurant.commander("Bob", "", 1, panier(2, 1), "", "").getId();
		egal(12.0, Restaurant.commandes().get(id).getTotal(), "separateurs dans un nom de plat");
		egal("poisson", Restaurant.sushis().get(2).getAllergenes(), "allergenes");
		refuse(() -> Restaurant.enregistrerSushi(2, "Maki", "x", Double.NaN, "maki", "", "poisson", false), "prix NaN");
		refuse(() -> Restaurant.enregistrerSushi(2, "Maki", "x", 5, "maki", "javascript:alert(1)", "poisson", false), "image hostile");
		refuse(() -> Restaurant.approvisionner(2, -5), "entree negative");
		refuse(() -> Restaurant.entier("abc"), "nombre illisible");
	}

	private static void commandesSimultanees() throws Exception {
		preparer();
		AtomicInteger acceptees = new AtomicInteger();
		ExecutorService clients = Executors.newFixedThreadPool(8);
		for (int i = 0; i < 40; i++) {
			clients.execute(() -> {
				try {
					Restaurant.commander("Client", "", 1, panier(1, 1), "", "");
					acceptees.incrementAndGet();
				} catch (Restaurant.Refus e) {
					// plus de stock : attendu
				}
			});
		}
		clients.shutdown();
		clients.awaitTermination(30, TimeUnit.SECONDS);
		egal(10, acceptees.get(), "dix portions, dix commandes");
		egal(10, Restaurant.commandes().size(), "aucune commande perdue");
		egal(0, Restaurant.sushis().get(1).getStock(), "stock jamais negatif");
	}

	private static void reservations() throws Exception {
		preparer();
		String demain = LocalDate.now(Restaurant.ZONE).plusDays(1).toString();
		Restaurant.reserver("Léa", "05 36 49 00 01", demain, "20:00", 12);
		Restaurant.reserver("Tom", "05 36 49 00 02", demain, "20:00", 12);
		refuse(() -> Restaurant.reserver("Eve", "05 36 49 00 03", demain, "20:00", 7), "creneau complet");
		Restaurant.changerStatutReservation(1, "annulee");
		Restaurant.reserver("Eve", "05 36 49 00 03", demain, "20:00", 7);
		egal(3, Restaurant.reservations().size(), "place liberee par une annulation");
		refuse(() -> Restaurant.changerStatutReservation(1, "confirmee"), "reservation annulee close");
		refuse(() -> Restaurant.reserver("Eve", "05 36 49 00 03", "2020-01-01", "20:00", 2), "date passee");
		refuse(() -> Restaurant.reserver("Eve", "05 36 49 00 03", demain, "03:00", 2), "heure hors service");
		refuse(() -> Restaurant.reserver("Eve", "abc", demain, "20:30", 2), "telephone");
		refuse(() -> Restaurant.reserver("Eve", "05 36 49 00 03", null, "20:30", 2), "sans date");
	}

	private static void anciensFichiers() throws Exception {
		preparer();
		ecrire("commandes.txt", "1;Ancien;;livree;1;1:2,99:1;2026-01-05 12:00");
		Commande c = Restaurant.commandes().get(1);
		egal(17.0, c.getTotal(), "ancien format relu");
		egal("", c.getCode(), "pas de code sur une ancienne commande");
	}

	private static void ligneIllisible() throws Exception {
		preparer();
		ecrire("commandes.txt", "ligne abimee", "2;Bob;;livree;1;1:2;2026-01-05 12:00");
		try {
			Restaurant.commander("Léa", "", 1, panier(1, 1), "", "");
			throw new AssertionError("la ligne abimee devait bloquer l ecriture");
		} catch (RuntimeException e) {
			List<String> lignes = Files.readAllLines(dossier.resolve("commandes.txt"), StandardCharsets.UTF_8);
			egal(2, lignes.size(), "fichier abime laisse intact");
		}
	}

	private static void demo() throws Exception {
		preparer();
		HashMap<Integer, Livraison> livraisons = FichierUtil.lireLivraisons();
		Livraison emporter = new Livraison();
		emporter.setId(2);
		emporter.setNom("À emporter");
		emporter.setType("emporte");
		livraisons.put(2, emporter);
		FichierUtil.ecrireLivraisons(livraisons);
		Demo.demarrer();
		for (int i = 0; i < 50 && Restaurant.reservations().isEmpty(); i++) {
			Thread.sleep(50);
		}
		egal(true, Restaurant.commandes().size() > 40, "commandes de demonstration");
		egal(7, Restaurant.reservations().size(), "reservations de demonstration");
	}

	private static void egal(Object attendu, Object obtenu, String quoi) {
		if (!attendu.equals(obtenu)) {
			throw new AssertionError(quoi + " : attendu " + attendu + ", obtenu " + obtenu);
		}
		reussis++;
	}

	private static void refuse(Runnable action, String quoi) {
		try {
			action.run();
		} catch (Restaurant.Refus e) {
			reussis++;
			return;
		}
		throw new AssertionError(quoi + " : aurait du etre refuse");
	}
}
