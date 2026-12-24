package metier;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * regles de gestion : chaque operation relit les fichiers, verifie puis enregistre, sans etre interrompue
 */
public class Restaurant {

	public static final ZoneId ZONE = ZoneId.of("Europe/Paris");
	public static final List<String> STATUTS_COMMANDE = Arrays.asList("en attente", "en preparation", "livree", Commande.STATUT_ANNULEE);
	public static final List<String> STATUTS_RESERVATION = Arrays.asList("en attente", "confirmee", "annulee");
	public static final List<String> CATEGORIES = Arrays.asList("nigiri", "maki", "sashimi", "accompagnement", "plateau", "dessert");
	public static final List<String> HEURES = Arrays.asList("12:00", "12:30", "13:00", "13:30", "19:00", "19:30", "20:00", "20:30", "21:00", "21:30");
	public static final int COUVERTS_PAR_CRENEAU = 30;

	static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final SecureRandom HASARD = new SecureRandom();

	/**
	 * verrou commun a SushiApp et SushiAdmin : chacune a sa copie de cette classe,
	 * mais une chaine internee est unique dans toute la machine virtuelle
	 */
	private static final Object VERROU = "sushi_data.verrou".intern();

	private Restaurant() {
	}

	/** erreur a montrer telle quelle a l utilisateur */
	public static class Refus extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public Refus(String message) {
			super(message);
		}
	}

	private static <T> T ensemble(Supplier<T> operation) {
		synchronized (VERROU) {
			return operation.get();
		}
	}

	static void remettreAZero(Runnable remplissage) {
		ensemble(() -> {
			remplissage.run();
			return null;
		});
	}

	// ----- commandes -----

	public static HashMap<Integer, Commande> commandes() {
		return ensemble(() -> FichierUtil.lireCommandes(FichierUtil.lireSushis(), FichierUtil.lireLivraisons()));
	}

	/** heures encore possibles aujourd hui, avec vingt minutes de preparation */
	public static List<String> heuresDuJour() {
		LocalTime limite = LocalTime.now(ZONE).plusMinutes(20);
		if (limite.isBefore(LocalTime.now(ZONE))) {
			return new ArrayList<>(); // il est presque minuit
		}
		return HEURES.stream().filter(h -> LocalTime.parse(h).isAfter(limite)).collect(Collectors.toList());
	}

	/** heure vide : des que possible */
	public static Commande commander(String client, String adresse, int idLivraison, Map<Integer, Integer> quantites, String heure, String note) {
		String nom = texte(client, "Votre nom", 80);
		if (!heure.isEmpty() && !heuresDuJour().contains(heure)) {
			throw new Refus("Cette heure n'est plus disponible.");
		}
		if (note.length() > 300) {
			throw new Refus("La précision pour la cuisine : 300 caractères au maximum.");
		}
		return ensemble(() -> {
			HashMap<Integer, Sushi> sushis = FichierUtil.lireSushis();
			HashMap<Integer, Livraison> livraisons = FichierUtil.lireLivraisons();
			HashMap<Integer, Commande> commandes = FichierUtil.lireCommandes(sushis, livraisons);
			Livraison livraison = livraisons.get(idLivraison);
			if (livraison == null) {
				throw new Refus("Choisissez un mode de livraison.");
			}
			Commande c = new Commande();
			c.setId(FichierUtil.prochainId(commandes));
			c.setClient(nom);
			c.setAdresse("domicile".equals(livraison.getType()) ? texte(adresse, "Votre adresse", 200) : "");
			c.setLivraison(livraison);
			c.setFraisLivraison(livraison.getTarif());
			c.setDate(LocalDateTime.now(ZONE).format(FORMAT_DATE));
			c.setCode(code());
			c.setHeure(heure);
			c.setNote(note.trim());
			for (Map.Entry<Integer, Integer> q : quantites.entrySet()) {
				Sushi sushi = sushis.get(q.getKey());
				if (sushi == null || q.getValue() <= 0) {
					continue;
				}
				if (q.getValue() > sushi.getStock()) {
					throw new Refus(sushi.isEnRupture() ? sushi.getNom() + " n'est plus disponible." : "Stock restant pour " + sushi.getNom() + " : " + sushi.getStock() + ".");
				}
				CommandeLigne l = new CommandeLigne();
				l.setSushi(sushi);
				l.setQuantite(q.getValue());
				l.setPrix(sushi.getPrix());
				l.setNom(sushi.getNom());
				c.ajouterLigne(l);
				sushi.retirerStock(q.getValue());
			}
			if (c.getLignes().isEmpty()) {
				throw new Refus("Votre panier est vide.");
			}
			commandes.put(c.getId(), c);
			FichierUtil.ecrireCommandes(commandes);
			FichierUtil.ecrireSushis(sushis);
			return c;
		});
	}

	/** une commande livree ou annulee est close ; l annulation rend les plats au stock, une seule fois */
	public static void changerStatutCommande(int id, String statut) {
		connu(STATUTS_COMMANDE, statut);
		ensemble(() -> {
			HashMap<Integer, Sushi> sushis = FichierUtil.lireSushis();
			HashMap<Integer, Commande> commandes = FichierUtil.lireCommandes(sushis, FichierUtil.lireLivraisons());
			Commande c = trouver(commandes, id);
			if (c.isAnnulee() || "livree".equals(c.getStatut())) {
				throw new Refus("Cette commande est close.");
			}
			if (Commande.STATUT_ANNULEE.equals(statut)) {
				c.getLignes().forEach(l -> l.getSushi().ajouterStock(l.getQuantite()));
				FichierUtil.ecrireSushis(sushis);
			}
			c.setStatut(statut);
			FichierUtil.ecrireCommandes(commandes);
			return c;
		});
	}

	// ----- reservations -----

	public static HashMap<Integer, Reservation> reservations() {
		return ensemble(FichierUtil::lireReservations);
	}

	public static Reservation reserver(String client, String telephone, String date, String heure, int personnes) {
		String nom = texte(client, "Votre nom", 80);
		if (telephone == null || !telephone.replaceAll("[ .-]", "").matches("\\+?[0-9]{8,15}")) {
			throw new Refus("Ce numéro de téléphone est incomplet.");
		}
		if (personnes < 1 || personnes > 12) {
			throw new Refus("Une réservation en ligne va de 1 à 12 personnes. Au-delà, appelez-nous.");
		}
		if (!HEURES.contains(heure)) {
			throw new Refus("Choisissez une heure de service.");
		}
		LocalDate jour;
		try {
			jour = LocalDate.parse(String.valueOf(date));
		} catch (DateTimeParseException e) {
			throw new Refus("Choisissez une date.");
		}
		LocalDateTime maintenant = LocalDateTime.now(ZONE);
		if (jour.atTime(LocalTime.parse(heure)).isBefore(maintenant)) {
			throw new Refus("Ce créneau est déjà passé.");
		}
		if (jour.isAfter(maintenant.toLocalDate().plusMonths(3))) {
			throw new Refus("Les réservations ouvrent trois mois à l'avance.");
		}
		return ensemble(() -> {
			HashMap<Integer, Reservation> h = FichierUtil.lireReservations();
			int couverts = h.values().stream().filter(r -> date.equals(r.getDate()) && heure.equals(r.getHeure()) && !"annulee".equals(r.getStatut()))
					.mapToInt(Reservation::getNbPersonnes).sum();
			if (couverts + personnes > COUVERTS_PAR_CRENEAU) {
				throw new Refus("Ce créneau est complet. Essayez une autre heure.");
			}
			Reservation r = new Reservation();
			r.setId(FichierUtil.prochainId(h));
			r.setClient(nom);
			r.setTelephone(telephone.trim());
			r.setDate(date);
			r.setHeure(heure);
			r.setNbPersonnes(personnes);
			r.setCode(code());
			h.put(r.getId(), r);
			FichierUtil.ecrireReservations(h);
			return r;
		});
	}

	public static void changerStatutReservation(int id, String statut) {
		connu(STATUTS_RESERVATION, statut);
		ensemble(() -> {
			HashMap<Integer, Reservation> h = FichierUtil.lireReservations();
			Reservation r = trouver(h, id);
			if ("annulee".equals(r.getStatut())) {
				throw new Refus("Cette réservation est déjà annulée.");
			}
			r.setStatut(statut);
			FichierUtil.ecrireReservations(h);
			return r;
		});
	}

	// ----- catalogue -----

	public static HashMap<Integer, Sushi> sushis() {
		return ensemble(FichierUtil::lireSushis);
	}

	public static HashMap<Integer, Livraison> livraisons() {
		return ensemble(FichierUtil::lireLivraisons);
	}

	public static HashMap<Integer, Recette> recettes() {
		return ensemble(FichierUtil::lireRecettes);
	}

	/** id nul : nouveau plat */
	public static void enregistrerSushi(Integer id, String nom, String description, double prix, String categorie, String image, String allergenes, boolean vegetarien) {
		connu(CATEGORIES, categorie);
		montant(prix, 0.01, 1000);
		if (image != null && !image.isEmpty() && !image.matches("https://\\S+")) {
			throw new Refus("La photo doit être une adresse https.");
		}
		// en demonstration, un visiteur ne doit pas pouvoir afficher n importe quelle image
		if (Demo.active() && image != null && !image.isEmpty() && !image.startsWith("https://images.unsplash.com/")) {
			throw new Refus("Dans la démonstration, les photos viennent uniquement d'Unsplash.");
		}
		String n = texte(nom, "Le nom", 80);
		String d = texte(description, "La description", 300);
		ensemble(() -> {
			HashMap<Integer, Sushi> h = FichierUtil.lireSushis();
			Sushi s = id == null ? new Sushi() : trouver(h, id);
			if (id == null) {
				s.setId(FichierUtil.prochainId(h));
			}
			s.setNom(n);
			s.setDescription(d);
			s.setPrix(prix);
			s.setCategorie(categorie);
			s.setImage(image == null ? "" : image);
			s.setAllergenes(allergenes == null ? "" : allergenes.trim());
			s.setVegetarien(vegetarien);
			h.put(s.getId(), s);
			FichierUtil.ecrireSushis(h);
			return s;
		});
	}

	public static void supprimerSushi(int id) {
		surSushis(h -> {
			trouver(h, id);
			h.remove(id);
		});
	}

	public static void approvisionner(int id, int quantite) {
		montant(quantite, 1, 10000);
		surSushis(h -> trouver(h, id).ajouterStock(quantite));
	}

	public static void changerSeuil(int id, int seuil) {
		montant(seuil, 0, 10000);
		surSushis(h -> trouver(h, id).setSeuilAlerte(seuil));
	}

	private static void surSushis(Consumer<HashMap<Integer, Sushi>> action) {
		ensemble(() -> {
			HashMap<Integer, Sushi> h = FichierUtil.lireSushis();
			action.accept(h);
			FichierUtil.ecrireSushis(h);
			return h;
		});
	}

	public static void changerTarif(int id, double tarif) {
		montant(tarif, 0, 100);
		ensemble(() -> {
			HashMap<Integer, Livraison> h = FichierUtil.lireLivraisons();
			trouver(h, id).setTarif(tarif);
			FichierUtil.ecrireLivraisons(h);
			return h;
		});
	}

	/** id nul : nouvelle recette */
	public static void enregistrerRecette(Integer id, String nom, String ingredients, String description) {
		String n = texte(nom, "Le nom", 80);
		String i = texte(ingredients, "Les ingrédients", 1000);
		String d = texte(description, "La préparation", 2000);
		ensemble(() -> {
			HashMap<Integer, Recette> h = FichierUtil.lireRecettes();
			Recette r = id == null ? new Recette() : trouver(h, id);
			if (id == null) {
				r.setId(FichierUtil.prochainId(h));
			}
			r.setNom(n);
			r.setIngredients(i);
			r.setDescription(d);
			h.put(r.getId(), r);
			FichierUtil.ecrireRecettes(h);
			return r;
		});
	}

	public static void supprimerRecette(int id) {
		ensemble(() -> {
			HashMap<Integer, Recette> h = FichierUtil.lireRecettes();
			trouver(h, id);
			h.remove(id);
			FichierUtil.ecrireRecettes(h);
			return h;
		});
	}

	// ----- verifications -----

	public static int entier(String valeur) {
		try {
			return Integer.parseInt(String.valueOf(valeur).trim());
		} catch (NumberFormatException e) {
			throw new Refus("Ce nombre est illisible.");
		}
	}

	public static double decimal(String valeur) {
		try {
			return Double.parseDouble(String.valueOf(valeur).trim().replace(',', '.'));
		} catch (NumberFormatException e) {
			throw new Refus("Ce montant est illisible.");
		}
	}

	private static void connu(List<String> valeurs, String valeur) {
		if (!valeurs.contains(valeur)) {
			throw new Refus("Choix inconnu.");
		}
	}

	private static void montant(double valeur, double min, double max) {
		// ecrit ainsi pour refuser aussi NaN
		if (!(valeur >= min && valeur <= max)) {
			throw new Refus("Cette valeur est hors limites.");
		}
	}

	private static String texte(String valeur, String nom, int max) {
		String v = valeur == null ? "" : valeur.trim();
		if (v.isEmpty()) {
			throw new Refus(nom + " : à remplir.");
		}
		if (v.length() > max) {
			throw new Refus(nom + " : " + max + " caractères au maximum.");
		}
		return v;
	}

	private static <T> T trouver(Map<Integer, T> h, int id) {
		T t = h.get(id);
		if (t == null) {
			throw new Refus("Cet élément n'existe plus.");
		}
		return t;
	}

	// 10 caracteres sans ambiguite (ni O ni 0, ni I ni 1)
	private static String code() {
		String lettres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
		StringBuilder sb = new StringBuilder();
		while (sb.length() < 10) {
			sb.append(lettres.charAt(HASARD.nextInt(lettres.length())));
		}
		return sb.toString();
	}
}
