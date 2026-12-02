package facade.soussysteme;

import facade.modele.Article;

/**
 * Exception métier levée quand un article commandé n'est pas disponible
 * en quantité suffisante en stock.
 *
 * Choix pédagogique : exception vérifiée (checked, hérite d'Exception).
 * Une rupture de stock est un cas métier attendu et récupérable par
 * l'appelant (proposer une commande partielle, prévenir le client...),
 * pas une erreur de programmation : on force donc explicitement le
 * client de la façade à la traiter (try/catch ou propagation explicite),
 * contrairement à une RuntimeException qui pourrait passer inaperçue.
 */
public class StockInsuffisantException extends Exception {

	private final Article article;
	private final int quantiteDemandee;
	private final int quantiteDisponible;

	public StockInsuffisantException(Article article, int quantiteDemandee, int quantiteDisponible) {
		super("Stock insuffisant pour " + article.getDesignation() + " (" + article.getReference() + ") : "
				+ quantiteDemandee + " demandé(s), " + quantiteDisponible + " disponible(s).");
		this.article = article;
		this.quantiteDemandee = quantiteDemandee;
		this.quantiteDisponible = quantiteDisponible;
	}

	public Article getArticle() {
		return article;
	}

	public int getQuantiteDemandee() {
		return quantiteDemandee;
	}

	public int getQuantiteDisponible() {
		return quantiteDisponible;
	}
}
