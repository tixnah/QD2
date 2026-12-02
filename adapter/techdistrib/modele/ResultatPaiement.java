package adapter.techdistrib.modele;

/**
 * Résultat d'une tentative de paiement, tel qu'attendu par le processus de
 * facturation de TechDistrib — quel que soit le moyen de paiement utilisé.
 */
public class ResultatPaiement {

	private final boolean reussi;
	private final String reference;
	private final String message;

	public ResultatPaiement(boolean reussi, String reference, String message) {
		this.reussi = reussi;
		this.reference = reference;
		this.message = message;
	}

	public boolean isReussi() {
		return reussi;
	}

	public String getReference() {
		return reference;
	}

	public String getMessage() {
		return message;
	}

	@Override
	public String toString() {
		return (reussi ? "SUCCES" : "ECHEC") + " - référence=" + reference + " - " + message;
	}
}
