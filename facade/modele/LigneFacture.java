package facade.modele;

/**
 * Une ligne de commande/facture : un article et une quantité.
 */
public class LigneFacture {

	private final Article article;
	private final int quantite;

	public LigneFacture(Article article, int quantite) {
		if (quantite <= 0) {
			throw new IllegalArgumentException("La quantité doit être strictement positive.");
		}
		this.article = article;
		this.quantite = quantite;
	}

	public Article getArticle() {
		return article;
	}

	public int getQuantite() {
		return quantite;
	}

	/** Montant HT de la seule ligne (prix unitaire x quantité). */
	public double getMontantHT() {
		return article.getPrixUnitaireHT() * quantite;
	}

	@Override
	public String toString() {
		return quantite + " x " + article.getDesignation()
				+ " = " + String.format("%.2f", getMontantHT()) + " EUR HT";
	}
}