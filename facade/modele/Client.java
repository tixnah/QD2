package facade.modele;

/**
 * Client de TechDistrib.
 */
public class Client {

	private final String nom;
	private final String email;
	private final boolean fidele;

	public Client(String nom, String email, boolean fidele) {
		this.nom = nom;
		this.email = email;
		this.fidele = fidele;
	}

	public String getNom() {
		return nom;
	}

	public String getEmail() {
		return email;
	}

	public boolean isFidele() {
		return fidele;
	}
}
