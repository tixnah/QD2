package chainofresponsability.approbation.modele;

/**
 * Décision finale rendue par la chaîne pour une DemandeApprobation donnée.
 */
public class ResultatApprobation {

	private final boolean approuve;
	private final String approbateur;
	private final String message;

	public ResultatApprobation(boolean approuve, String approbateur, String message) {
		this.approuve = approuve;
		this.approbateur = approbateur;
		this.message = message;
	}

	public boolean isApprouve() {
		return approuve;
	}

	public String getApprobateur() {
		return approbateur;
	}

	public String getMessage() {
		return message;
	}

	@Override
	public String toString() {
		return (approuve ? "APPROUVEE" : "REFUSEE") + " - approbateur=" + approbateur + " - " + message;
	}
}
