package facade.soussysteme;

/**
 * Sous-système : envoi de la facture au client.
 * Simulation : pas de serveur SMTP réel, on se contente de tracer l'action
 * (cf. énoncé 4.2 : "peut se contenter d'afficher son action sur la sortie standard").
 */
public class EmailService {

	public void envoyerFacture(String email, String contenu) {
		System.out.println("[EmailService] Envoi de la facture à " + email + " (" + contenu.length() + " caractères).");
	}
}
