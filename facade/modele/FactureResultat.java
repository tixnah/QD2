package facade.modele;

/**
 * Récapitulatif renvoyé par la façade après émission d'une facture.
 * C'est le seul objet que le client manipule en sortie : il n'a pas besoin
 * de connaître les objets internes utilisés par le sous-système.
 */
public class FactureResultat {

	private final String reference;
	private final double montantHT;
	private final double remise;
	private final double montantTVA;
	private final double montantTTC;
	private final String contenuFacture;

	public FactureResultat(String reference, double montantHT, double remise,
	                       double montantTVA, double montantTTC, String contenuFacture) {
		this.reference = reference;
		this.montantHT = montantHT;
		this.remise = remise;
		this.montantTVA = montantTVA;
		this.montantTTC = montantTTC;
		this.contenuFacture = contenuFacture;
	}

	public String getReference() {
		return reference;
	}

	public double getMontantHT() {
		return montantHT;
	}

	public double getRemise() {
		return remise;
	}

	public double getMontantTVA() {
		return montantTVA;
	}

	public double getMontantTTC() {
		return montantTTC;
	}

	public String getContenuFacture() {
		return contenuFacture;
	}

	@Override
	public String toString() {
		return contenuFacture;
	}
}
