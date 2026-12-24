package metier;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/**
 * mode demonstration (SUSHI_DEMO=true) : acces libre au back-office,
 * donnees fictives remises a zero au demarrage puis toutes les six heures
 */
public class Demo {

	private static final long SIX_HEURES = 6 * 60 * 60 * 1000L;
	private static final String[] CLIENTS = {"Camille Roux", "Hugo Lambert", "Inès Fabre", "Louis Garnier", "Sarah Perrin", "Tom Vidal", "Nora Collin", "Paul Mercier"};

	private Demo() {
	}

	public static boolean active() {
		return "true".equals(System.getenv("SUSHI_DEMO"));
	}

	/** une seule des deux applications s en charge ; le minuteur s arrete avec elle */
	public static Timer demarrer() {
		Timer minuteur = new Timer("demo", true);
		minuteur.schedule(new TimerTask() {
			@Override
			public void run() {
				Restaurant.remettreAZero(Demo::remplir);
			}
		}, 0, SIX_HEURES);
		return minuteur;
	}

	static void remplir() {
		FichierUtil.copierModeles(true);
		Random hasard = new Random(7);
		LocalDate jour = LocalDate.now(Restaurant.ZONE);
		HashMap<Integer, Livraison> livraisons = FichierUtil.lireLivraisons();
		HashMap<Integer, Commande> commandes = new HashMap<>();
		Object[] plats = FichierUtil.lireSushis().values().toArray();
		for (int j = 13; j >= 0; j--) {
			int nombre = j == 0 ? 5 : 3 + hasard.nextInt(5);
			for (int k = 0; k < nombre; k++) {
				Commande c = new Commande();
				c.setId(commandes.size() + 1);
				c.setClient(CLIENTS[hasard.nextInt(CLIENTS.length)]);
				c.setLivraison(livraisons.get(1 + hasard.nextInt(3)));
				c.setAdresse("domicile".equals(c.getLivraison().getType()) ? (1 + hasard.nextInt(80)) + " rue des Essais, Bordeaux" : "");
				c.setFraisLivraison(c.getLivraison().getTarif());
				LocalDateTime heure = j > 0 ? jour.minusDays(j).atTime(12 + k, hasard.nextInt(60)) : LocalDateTime.now(Restaurant.ZONE).minusMinutes((5 - k) * 9);
				c.setDate(heure.format(Restaurant.FORMAT_DATE));
				c.setStatut(j > 0 ? (hasard.nextInt(14) == 0 ? "annulee" : "livree") : k < 2 ? "livree" : k == 2 ? "en preparation" : "en attente");
				if (j == 0 && k == 4) {
					c.setNote("Sans wasabi, merci");
				}
				int premier = hasard.nextInt(plats.length);
				for (int n = 0; n < 1 + hasard.nextInt(3); n++) {
					Sushi s = (Sushi) plats[(premier + n * 4) % plats.length];
					CommandeLigne l = new CommandeLigne();
					l.setSushi(s);
					l.setQuantite(1 + hasard.nextInt(2));
					l.setPrix(s.getPrix());
					l.setNom(s.getNom());
					c.ajouterLigne(l);
				}
				commandes.put(c.getId(), c);
			}
		}
		HashMap<Integer, Reservation> reservations = new HashMap<>();
		for (int k = 0; k < 7; k++) {
			Reservation r = new Reservation();
			r.setId(k + 1);
			r.setClient(CLIENTS[k]);
			r.setDate(jour.plusDays(k / 3).toString());
			r.setHeure(Restaurant.HEURES.get(4 + k % 5));
			r.setNbPersonnes(2 + hasard.nextInt(5));
			// numeros reserves a la fiction par l Arcep
			r.setTelephone("05 36 49 00 0" + k);
			r.setStatut(k % 3 == 1 ? "en attente" : "confirmee");
			reservations.put(r.getId(), r);
		}
		FichierUtil.ecrireCommandes(commandes);
		FichierUtil.ecrireReservations(reservations);
	}
}
