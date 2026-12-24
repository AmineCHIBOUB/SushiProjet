package metier;

/**
 * une ligne dans une commande : sushi + quantite
 */
public class CommandeLigne {

	// prix et nom au moment de la commande : une facture ne change plus ensuite
	private double prix;
	private String nom;


	private Sushi sushi;
	private int quantite;

	public CommandeLigne() {
		// TODO Auto-generated constructor stub
	}

	// calcul du sous total de la ligne
	public double getSousTotal() {
		return prix * quantite;
	}

	public Sushi getSushi() {
		return sushi;
	}
	public void setSushi(Sushi sushi) {
		this.sushi = sushi;
	}
	public int getQuantite() {
		return quantite;
	}
	public void setQuantite(int quantite) {
		this.quantite = quantite;
	}

	public double getPrix() {
		return prix;
	}

	public void setPrix(double prix) {
		this.prix = prix;
	}

	public String getNom() {
		return nom;
	}

	public void setNom(String nom) {
		this.nom = nom;
	}
}
