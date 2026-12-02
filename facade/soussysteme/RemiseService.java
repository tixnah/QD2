package facade.soussysteme;

import facade.modele.Client;

/**
 * Sous-système : calcul de la remise commerciale.
 */
public class RemiseService {

	/** Bonus 4.5 : taux configurable plutôt que codé en dur. */
	private static final double TAUX_REMISE_FIDELE = 0.10;

	public double calculerRemise(Client client, double montantHT) {
		if (client.isFidele()) {
			return montantHT * TAUX_REMISE_FIDELE;
		}
		return 0.0;
	}
}
