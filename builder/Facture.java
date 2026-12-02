package builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Ligne de facture (immuable)
record LigneFacture(String designation, int quantite, BigDecimal prixUnitaireHT) {
	BigDecimal totalHT() {
		return prixUnitaireHT.multiply(BigDecimal.valueOf(quantite));
	}
}

// Produit : objet immuable, constructeur privé
final class Facture {
	private final String numero;
	private final String client;
	private final LocalDate date;
	private final List<LigneFacture> lignes;
	private final BigDecimal tauxTva;
	private final String adresseLivraison; // optionnel

	protected Facture(Builder b) {
		this.numero = b.numero;
		this.client = b.client;
		this.date = b.date;
		this.lignes = Collections.unmodifiableList(new ArrayList<>(b.lignes));
		this.tauxTva = b.tauxTva;
		this.adresseLivraison = b.adresseLivraison;
	}

	public BigDecimal totalHT() {
		return lignes.stream().map(LigneFacture::totalHT)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public BigDecimal totalTVA() {
		return totalHT().multiply(tauxTva);
	}

	public BigDecimal totalTTC() {
		return totalHT().add(totalTVA());
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("Facture ").append(numero).append(" du ").append(date)
				.append("\nClient : ").append(client);
		if (adresseLivraison != null) sb.append("\nLivraison : ").append(adresseLivraison);
		sb.append("\n");
		lignes.forEach(l -> sb.append(String.format("  %-20s x%d  %8.2f EUR%n",
				l.designation(), l.quantite(), l.totalHT())));
		sb.append(String.format("HT : %.2f | TVA : %.2f | TTC : %.2f",
				totalHT(), totalTVA(), totalTTC()));
		return sb.toString();
	}
}
