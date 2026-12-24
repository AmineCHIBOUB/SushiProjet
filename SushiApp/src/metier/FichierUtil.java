package metier;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * lecture et ecriture des fichiers texte partages par les deux applications
 * un enregistrement par ligne, champs separes par des points-virgules
 */
public class FichierUtil {

	private static final String[] MODELES = {"sushis.txt", "recettes.txt", "livraisons.txt"};

	private static Path dossier;
	private static Path modeles;

	private FichierUtil() {
	}

	/**
	 * dossier de donnees : la variable SUSHI_DATA si elle existe,
	 * sinon le dossier sushi_data a cote des applications dans Tomcat
	 */
	public static synchronized void init(String cheminReel) {
		if (dossier != null) {
			return;
		}
		String choisi = System.getenv("SUSHI_DATA");
		Path cible = choisi != null && !choisi.isEmpty() ? new File(choisi).toPath()
				: new File(cheminReel).getAbsoluteFile().getParentFile().toPath().resolve("sushi_data");
		try {
			Files.createDirectories(cible);
		} catch (IOException e) {
			throw new IllegalStateException("Dossier de donnees inaccessible : " + cible, e);
		}
		dossier = cible;
		modeles = new File(cheminReel, "data").toPath();
		copierModeles(false);
	}

	/** copie le menu livre avec l application, au premier lancement ou pour remettre la demonstration a zero */
	static synchronized void copierModeles(boolean remplacer) {
		try {
			for (String nom : MODELES) {
				Path modele = modeles.resolve(nom);
				if (Files.exists(modele) && (remplacer || !Files.exists(dossier.resolve(nom)))) {
					Files.copy(modele, dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Copie du menu impossible", e);
		}
	}

	// pour les tests
	static synchronized void utiliser(Path autre) {
		dossier = autre;
		modeles = autre.resolve("modeles");
	}

	public static HashMap<Integer, Sushi> lireSushis() {
		HashMap<Integer, Sushi> h = new HashMap<>();
		for (String[] p : lire("sushis.txt")) {
			Sushi s = new Sushi();
			s.setId(Integer.parseInt(p[0]));
			s.setNom(p[1]);
			s.setDescription(p[2]);
			s.setPrix(Double.parseDouble(p[3]));
			s.setCategorie(p[4]);
			s.setImage(champ(p, 5, ""));
			s.setStock(Integer.parseInt(champ(p, 6, String.valueOf(Sushi.STOCK_DEFAUT))));
			s.setSeuilAlerte(Integer.parseInt(champ(p, 7, String.valueOf(Sushi.SEUIL_DEFAUT))));
			s.setAllergenes(champ(p, 8, ""));
			s.setVegetarien("oui".equals(champ(p, 9, "")));
			h.put(s.getId(), s);
		}
		return h;
	}

	public static void ecrireSushis(Map<Integer, Sushi> h) {
		ecrire("sushis.txt", h, s -> ligne(s.getId(), s.getNom(), s.getDescription(), s.getPrix(), s.getCategorie(), s.getImage(), s.getStock(), s.getSeuilAlerte(), s.getAllergenes(), s.isVegetarien() ? "oui" : ""));
	}

	public static HashMap<Integer, Recette> lireRecettes() {
		HashMap<Integer, Recette> h = new HashMap<>();
		for (String[] p : lire("recettes.txt")) {
			Recette r = new Recette();
			r.setId(Integer.parseInt(p[0]));
			r.setNom(p[1]);
			r.setIngredients(p[2]);
			r.setDescription(champ(p, 3, ""));
			h.put(r.getId(), r);
		}
		return h;
	}

	public static void ecrireRecettes(Map<Integer, Recette> h) {
		ecrire("recettes.txt", h, r -> ligne(r.getId(), r.getNom(), r.getIngredients(), r.getDescription()));
	}

	public static HashMap<Integer, Livraison> lireLivraisons() {
		HashMap<Integer, Livraison> h = new HashMap<>();
		for (String[] p : lire("livraisons.txt")) {
			Livraison l = new Livraison();
			l.setId(Integer.parseInt(p[0]));
			l.setNom(p[1]);
			l.setTarif(Double.parseDouble(p[2]));
			l.setType(champ(p, 3, "domicile"));
			h.put(l.getId(), l);
		}
		return h;
	}

	public static void ecrireLivraisons(Map<Integer, Livraison> h) {
		ecrire("livraisons.txt", h, l -> ligne(l.getId(), l.getNom(), l.getTarif(), l.getType()));
	}

	/**
	 * un article s ecrit idSushi:quantite:prix:nom
	 * les anciens fichiers n ont que idSushi:quantite : on prend alors le prix et le nom actuels
	 */
	public static HashMap<Integer, Commande> lireCommandes(Map<Integer, Sushi> sushis, Map<Integer, Livraison> livraisons) {
		HashMap<Integer, Commande> h = new HashMap<>();
		for (String[] p : lire("commandes.txt")) {
			Commande c = new Commande();
			c.setId(Integer.parseInt(p[0]));
			c.setClient(p[1]);
			c.setAdresse(p[2]);
			c.setStatut(p[3]);
			c.setLivraison(livraisons.get(Integer.parseInt(p[4])));
			for (String article : champ(p, 5, "").split(",")) {
				String[] a = article.split(":", 4);
				Sushi sushi = article.isEmpty() ? null : sushis.get(Integer.parseInt(a[0]));
				if (sushi == null) {
					if (a.length < 4) {
						continue; // ancien format et plat supprime : rien a afficher
					}
					sushi = new Sushi();
					sushi.setId(Integer.parseInt(a[0]));
				}
				CommandeLigne l = new CommandeLigne();
				l.setSushi(sushi);
				l.setQuantite(Integer.parseInt(a[1]));
				l.setPrix(a.length > 2 ? Double.parseDouble(a[2]) : sushi.getPrix());
				l.setNom(a.length > 3 ? a[3] : sushi.getNom());
				c.ajouterLigne(l);
			}
			c.setDate(champ(p, 6, ""));
			c.setFraisLivraison(Double.parseDouble(champ(p, 7, String.valueOf(c.getLivraison() != null ? c.getLivraison().getTarif() : 0))));
			c.setCode(champ(p, 8, ""));
			c.setHeure(champ(p, 9, ""));
			c.setNote(champ(p, 10, ""));
			h.put(c.getId(), c);
		}
		return h;
	}

	public static void ecrireCommandes(Map<Integer, Commande> h) {
		ecrire("commandes.txt", h, c -> {
			StringBuilder articles = new StringBuilder();
			for (CommandeLigne l : c.getLignes()) {
				articles.append(articles.length() > 0 ? "," : "").append(l.getSushi().getId()).append(":").append(l.getQuantite())
						.append(":").append(l.getPrix()).append(":").append(l.getNom().replace(',', ' ').replace(';', ' '));
			}
			return ligne(c.getId(), c.getClient(), c.getAdresse(), c.getStatut(), c.getLivraison() != null ? c.getLivraison().getId() : 0,
					articles, c.getDate(), c.getFraisLivraison(), c.getCode(), c.getHeure(), c.getNote());
		});
	}

	public static HashMap<Integer, Reservation> lireReservations() {
		HashMap<Integer, Reservation> h = new HashMap<>();
		for (String[] p : lire("reservations.txt")) {
			Reservation r = new Reservation();
			r.setId(Integer.parseInt(p[0]));
			r.setClient(p[1]);
			r.setDate(p[2]);
			r.setHeure(p[3]);
			r.setNbPersonnes(Integer.parseInt(p[4]));
			r.setTelephone(p[5]);
			r.setStatut(champ(p, 6, "en attente"));
			r.setCode(champ(p, 7, ""));
			h.put(r.getId(), r);
		}
		return h;
	}

	public static void ecrireReservations(Map<Integer, Reservation> h) {
		ecrire("reservations.txt", h, r -> ligne(r.getId(), r.getClient(), r.getDate(), r.getHeure(), r.getNbPersonnes(), r.getTelephone(), r.getStatut(), r.getCode()));
	}

	public static int prochainId(Map<Integer, ?> h) {
		return h.keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
	}

	private static String champ(String[] p, int i, String defaut) {
		return p.length > i && !p[i].isEmpty() ? p[i] : defaut;
	}

	// un point-virgule ou un retour a la ligne saisi par un client casserait le fichier
	private static String ligne(Object... champs) {
		StringBuilder sb = new StringBuilder();
		for (Object champ : champs) {
			sb.append(sb.length() > 0 ? ";" : "").append(champ == null ? "" : champ.toString().replace(';', ',').replaceAll("\\p{Cntrl}+", " ").trim());
		}
		return sb.toString();
	}

	// une ligne illisible provoque une erreur : l ignorer la ferait disparaitre a la prochaine ecriture
	private static List<String[]> lire(String nom) {
		List<String[]> lignes = new ArrayList<>();
		Path fichier = dossier.resolve(nom);
		if (!Files.exists(fichier)) {
			return lignes;
		}
		try {
			for (String l : Files.readAllLines(fichier, StandardCharsets.UTF_8)) {
				if (!l.trim().isEmpty()) {
					lignes.add(l.split(";", -1));
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException("Lecture impossible : " + nom, e);
		}
		return lignes;
	}

	// ecriture dans un fichier temporaire puis remplacement : jamais de fichier a moitie ecrit
	private static <T> void ecrire(String nom, Map<Integer, T> elements, Function<T, String> enLigne) {
		List<String> lignes = new ArrayList<>();
		for (T e : elements.values()) {
			lignes.add(enLigne.apply(e));
		}
		try {
			Path temporaire = Files.createTempFile(dossier, nom, ".tmp");
			Files.write(temporaire, lignes, StandardCharsets.UTF_8);
			Files.move(temporaire, dossier.resolve(nom), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new IllegalStateException("Ecriture impossible : " + nom, e);
		}
	}
}
