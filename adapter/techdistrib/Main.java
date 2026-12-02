package adapter.techdistrib;

import adapter.techdistrib.modele.Client;
import adapter.techdistrib.modele.ResultatPaiement;
import adapter.techdistrib.paiement.MoyenPaiement;
import adapter.techdistrib.paiement.PaiementEspeces;
import adapter.techdistrib.paiement.adapter.AdaptateurBanquePartenaire;
import adapter.techdistrib.paiement.externe.BanquePartenaireAPI;

/**
 * Classe cliente de démonstration (section 4.5 de l'énoncé).
 *
 * Point essentiel : le code qui appelle payer(client, montant) est
 * RIGOUREUSEMENT IDENTIQUE quel que soit le moyen de paiement utilisé.
 * BanquePartenaireAPI n'apparaît qu'à un seul endroit : au moment de
 * construire l'adaptateur.
 */
public class Main {

	public static void main(String[] args) {

		Client client = new Client("Julie Martin", "julie.martin@example.com");

		// Scénario 1 : paiement en espèces (implémentation native de MoyenPaiement)
		System.out.println(">>> Scénario 1 : paiement en espèces\n");
		MoyenPaiement moyenPaiement1 = new PaiementEspeces();
		effectuerPaiementEtAfficher(moyenPaiement1, client, 149.90);

		// Scénario 2 : paiement via la banque partenaire, montant normal (succès attendu)
		System.out.println("\n>>> Scénario 2 : paiement via la banque partenaire (montant normal)\n");
		MoyenPaiement moyenPaiement2 = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
		effectuerPaiementEtAfficher(moyenPaiement2, client, 1024.70);

		// Scénario 3 : paiement via la banque partenaire, montant au-delà du plafond simulé (échec attendu)
		System.out.println("\n>>> Scénario 3 : paiement via la banque partenaire (montant excessif)\n");
		MoyenPaiement moyenPaiement3 = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
		effectuerPaiementEtAfficher(moyenPaiement3, client, 7500.00);
	}

	/**
	 * Cette méthode ne connaît QUE l'interface MoyenPaiement : elle fonctionne
	 * indifféremment avec PaiementEspeces ou avec AdaptateurBanquePartenaire,
	 * sans aucune modification.
	 */
	private static void effectuerPaiementEtAfficher(MoyenPaiement moyenPaiement, Client client, double montantTTC) {
		ResultatPaiement resultat = moyenPaiement.payer(client, montantTTC);
		System.out.println("Montant : " + String.format("%.2f", montantTTC) + " EUR");
		System.out.println("Résultat : " + resultat);
	}
}
