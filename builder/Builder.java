package builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Builder
public class Builder {
	String numero;
	String client;
	LocalDate date = LocalDate.now();          // valeur par défaut
	final List<LigneFacture> lignes = new ArrayList<>();
	BigDecimal tauxTva = new BigDecimal("0.20"); // valeur par défaut
	String adresseLivraison;

	public Builder numero(String numero) { this.numero = numero; return this; }
	public Builder client(String client) { this.client = client; return this; }
	public Builder date(LocalDate date) { this.date = date; return this; }
	public Builder tauxTva(String taux) { this.tauxTva = new BigDecimal(taux); return this; }
	public Builder adresseLivraison(String a) { this.adresseLivraison = a; return this; }

	public Builder ajouterLigne(String designation, int quantite, String prixHT) {
		if (quantite <= 0) throw new IllegalArgumentException("Quantité invalide");
		lignes.add(new LigneFacture(designation, quantite, new BigDecimal(prixHT)));
		return this;
	}

	public Facture build() {
		if (numero == null || numero.isBlank())
			throw new IllegalStateException("Numéro obligatoire");
		if (client == null || client.isBlank())
			throw new IllegalStateException("Client obligatoire");
		if (lignes.isEmpty())
			throw new IllegalStateException("Au moins une ligne requise");
		return new Facture(this);
	}
}
