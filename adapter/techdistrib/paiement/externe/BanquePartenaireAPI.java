package adapter.techdistrib.paiement.externe;

/**
		* Adaptee : bibliothèque cliente imposée par la banque partenaire.
 * Représente du code TIERS, livré tel quel (typiquement un .jar fourni par le
		* partenaire) : on ne le modifie jamais pour le faire correspondre à nos
 * propres interfaces. Son interface et sa sémantique sont volontairement très
 * différentes de MoyenPaiement (voir tableau des incompatibilités, section 3) :
		*   - montant exprimé en centimes (long), pas en euros (double) ;
		*   - identification du client par une simple chaîne, pas par un objet Client ;
 *   - retour d'un code de statut entier à interpréter via getLibelleStatut(),
		*     pas d'objet métier.
		*
		* Simulation déterministe pour les besoins du TP (pas de vrai réseau bancaire) :
		*   - montant <= 0 centimes            -> code 2 (erreur technique)
		*   - montant > 500 000 centimes       -> code 1 (fonds insuffisants), au-delà
 *                                          du "plafond" simulé de 5000 EUR
 *   - sinon                            -> code 0 (succès)
 */

public class BanquePartenaireAPI {

	private static final long PLAFOND_CENTIMES = 500_000L; // 5000,00 EUR

	public int initierTransaction(String idClient, long montantEnCentimes) {
		if (montantEnCentimes <= 0) {
			return 2; // erreur technique : montant invalide
		}
		if (montantEnCentimes > PLAFOND_CENTIMES) {
			return 1; // fonds insuffisants (plafond simulé dépassé)
		}
		return 0; // succès
	}

	public String getLibelleStatut(int codeStatut) {
		return switch (codeStatut) {
			case 0 -> "Transaction acceptée";
			case 1 -> "Fonds insuffisants";
			case 2 -> "Erreur technique";
			default -> "Code de statut inconnu (" + codeStatut + ")";
		};
	}
}
