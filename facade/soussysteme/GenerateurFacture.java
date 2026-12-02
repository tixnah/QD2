package facade.soussysteme;

import facade.modele.Client;
import facade.modele.LigneFacture;

import java.util.List;

/**
 * Sous-système : mise en forme du document de facture (texte structuré).
 * Ne sait rien de la TVA/remise "métier" au-delà des montants qu'on lui transmet :
 * il se contente de les mettre en forme.
 */
public class GenerateurFacture {

	public String genererFacture(String reference, Client client, List<LigneFacture> lignes,
	                             double montantHT, double remise, double montantTVA, double montantTTC) {
		StringBuilder sb = new StringBuilder();
		sb.append("=========================================\n");
		sb.append("           FACTURE ").append(reference).append('\n');
		sb.append("=========================================\n");
		sb.append("Client : ").append(client.getNom()).append(" <").append(client.getEmail()).append(">\n");
		sb.append("-----------------------------------------\n");
		for (LigneFacture ligne : lignes) {
			sb.append(String.format("  %-28s %8.2f EUR%n", ligne.getArticle().getDesignation()
					+ " x" + ligne.getQuantite(), ligne.getMontantHT()));
		}
		sb.append("-----------------------------------------\n");
		sb.append(String.format("  %-28s %8.2f EUR%n", "Total HT", montantHT));
		sb.append(String.format("  %-28s %8.2f EUR%n", "Remise fidélité", -remise));
		sb.append(String.format("  %-28s %8.2f EUR%n", "TVA (20%)", montantTVA));
		sb.append("-----------------------------------------\n");
		sb.append(String.format("  %-28s %8.2f EUR%n", "TOTAL TTC", montantTTC));
		sb.append("=========================================\n");
		return sb.toString();
	}
}
