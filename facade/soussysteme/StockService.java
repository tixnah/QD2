package facade.soussysteme;

import facade.modele.Article;

import java.util.HashMap;
import java.util.Map;

/**
 * Sous-système : gestion du stock.
 * Ne connaît rien des autres services (remise, TVA, email...) : responsabilité unique.
 */
public class StockService {

	/** Stock simulé en mémoire : référence article -> quantité disponible. */
	private final Map<String, Integer> stock = new HashMap<>();

	/** Permet d'initialiser/alimenter le stock (utilisé par les tests et la démo). */
	public void approvisionner(Article article, int quantite) {
		stock.merge(article.getReference(), quantite, Integer::sum);
	}

	/** Signature imposée par l'énoncé (section 4, tableau des classes). */
	public boolean verifierDisponibilite(Article article, int quantite) {
		return getQuantiteDisponible(article) >= quantite;
	}

	public int getQuantiteDisponible(Article article) {
		return stock.getOrDefault(article.getReference(), 0);
	}

	/** Décrémente le stock après une vente effective (appelé par la façade en fin de traitement). */
	public void decrementer(Article article, int quantite) {
		stock.computeIfPresent(article.getReference(), (ref, qte) -> qte - quantite);
	}
}
