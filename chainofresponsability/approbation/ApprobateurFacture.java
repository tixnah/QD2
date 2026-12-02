package chainofresponsability.approbation;

import chainofresponsability.approbation.modele.DemandeApprobation;
import chainofresponsability.approbation.modele.ResultatApprobation;

/**
 * Gestionnaire abstrait de la chaîne de responsabilité.
 *
 * traiter(...) est la méthode modèle (template method) : elle est déclarée
 * final pour garantir que TOUS les maillons appliquent la même logique de
 * propagation (je traite, ou je transmets à mon successeur). Seules les
 * règles métier peutApprouver(...) et approuver(...) varient d'un maillon à
 * l'autre, c'est ce que chaque sous-classe doit définir.
 *
 * Remarque de nommage (utile pour le bonus 4.6, section ControleFournisseur
 * du corrigé) : "approuver" désigne ici « ce maillon rend la décision finale »,
 * pas nécessairement une décision positive, un maillon peut très bien
 * répondre par un ResultatApprobation refusé dans sa méthode approuver(...).
 */
public abstract class ApprobateurFacture {

	private ApprobateurFacture successeur;

	public void setSuccesseur(ApprobateurFacture successeur) {
		this.successeur = successeur;
	}

	public final ResultatApprobation traiter(DemandeApprobation demande) {
		// Traçabilité (bonus 4.6) : journalise chaque maillon traversé.
		System.out.println("[Chaîne] " + getClass().getSimpleName() + " examine la demande "
				+ demande.getReference() + " (" + String.format("%.2f", demande.getMontant()) + " EUR)");

		if (peutApprouver(demande)) {
			return approuver(demande);
		}
		if (successeur != null) {
			return successeur.traiter(demande);
		}
		return new ResultatApprobation(false, null,
				"Aucun approbateur disponible pour cette demande.");
	}

	protected abstract boolean peutApprouver(DemandeApprobation demande);

	protected abstract ResultatApprobation approuver(DemandeApprobation demande);
}
