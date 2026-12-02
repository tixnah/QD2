package adapter.techdistrib.modele;

/**
 * Client de TechDistrib (version simplifiée pour ce TP : seuls le nom et
 * l'email nous intéressent côté paiement).
 */
public class Client {

	private final String nom;
	private final String email;

	public Client(String nom, String email) {
		this.nom = nom;
		this.email = email;
	}

	public String getNom() {
		return nom;
	}

	public String getEmail() {
		return email;
	}
}
