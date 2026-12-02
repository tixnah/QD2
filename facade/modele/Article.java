package facade.modele;

/**
 * Article du catalogue TechDistrib.
 * Classe modèle simple, immuable : aucune logique métier, uniquement des données.
 */
public class Article {

	private final String reference;
	private final String designation;
	private final double prixUnitaireHT;

	public Article(String reference, String designation, double prixUnitaireHT) {
		this.reference = reference;
		this.designation = designation;
		this.prixUnitaireHT = prixUnitaireHT;
	}

	public String getReference() {
		return reference;
	}

	public String getDesignation() {
		return designation;
	}

	public double getPrixUnitaireHT() {
		return prixUnitaireHT;
	}

	@Override
	public String toString() {
		return designation + " (" + reference + ") - " + String.format("%.2f", prixUnitaireHT) + " EUR HT";
	}
}
