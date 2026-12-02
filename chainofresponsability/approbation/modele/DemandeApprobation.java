package chainofresponsability.approbation.modele;

/**
 * Demande d'approbation d'une facture fournisseur, soumise au premier
 * maillon de la chaîne de responsabilité.
 */
public class DemandeApprobation {

	private final String reference;
	private final String fournisseur;
	private final double montant;
	private final String description;

	public DemandeApprobation(String reference, String fournisseur, double montant, String description) {
		this.reference = reference;
		this.fournisseur = fournisseur;
		this.montant = montant;
		this.description = description;
	}

	public String getReference() {
		return reference;
	}

	public String getFournisseur() {
		return fournisseur;
	}

	public double getMontant() {
		return montant;
	}

	public String getDescription() {
		return description;
	}
}
