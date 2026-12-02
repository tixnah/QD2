package facade.soussysteme;

/**
 * Sous-système : enregistrement de l'écriture comptable dans le journal des ventes.
 * Simulation : pas de base de données réelle, on trace l'écriture.
 */
public class ComptabiliteService {

	public void enregistrerEcriture(String reference, double montantTTC) {
		System.out.println("[ComptabiliteService] Écriture enregistrée : facture " + reference
				+ " - " + String.format("%.2f", montantTTC) + " EUR TTC.");
	}
}
