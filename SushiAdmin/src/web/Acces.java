package web;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * verification des identifiants du back-office
 * ils sont lus dans les variables d environnement du serveur, jamais dans le code
 */
public class Acces {

	public static final String SESSION = "adminConnecte";

	private Acces() {
	}

	// vrai si les deux variables sont definies
	public static boolean estConfigure() {
		return !vide(System.getenv("SUSHI_ADMIN_USER")) && !vide(System.getenv("SUSHI_ADMIN_PASSWORD"));
	}

	public static boolean verifier(String utilisateur, String motDePasse) {
		return verifier(utilisateur, motDePasse, System.getenv("SUSHI_ADMIN_USER"), System.getenv("SUSHI_ADMIN_PASSWORD"));
	}

	// sans configuration, personne ne peut se connecter
	static boolean verifier(String utilisateur, String motDePasse, String attenduUtilisateur, String attenduMotDePasse) {
		if (utilisateur == null || motDePasse == null || vide(attenduUtilisateur) || vide(attenduMotDePasse)) {
			return false;
		}
		// & et non && : les deux comparaisons sont toujours faites, le temps de reponse ne revele rien
		return egal(utilisateur, attenduUtilisateur) & egal(motDePasse, attenduMotDePasse);
	}

	private static boolean egal(String a, String b) {
		return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
	}

	private static boolean vide(String s) {
		return s == null || s.isEmpty();
	}
}
