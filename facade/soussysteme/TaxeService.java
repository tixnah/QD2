package facade.soussysteme;

/**
 * Sous-système : calcul de la TVA.
 */
public class TaxeService {

	/** Bonus 4.5 : taux configurable via le constructeur (valeur par défaut = 20 %). */
	private final double tauxTVA;

	public TaxeService() {
		this(0.20);
	}

	public TaxeService(double tauxTVA) {
		this.tauxTVA = tauxTVA;
	}

	public double calculerTVA(double montantHT) {
		return montantHT * tauxTVA;
	}
}
