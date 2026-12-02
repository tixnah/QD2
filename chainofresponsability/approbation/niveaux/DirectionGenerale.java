package chainofresponsability.approbation.niveaux;

import chainofresponsability.approbation.ApprobateurFacture;
import chainofresponsability.approbation.modele.DemandeApprobation;
import chainofresponsability.approbation.modele.ResultatApprobation;

/**
 * Dernier maillon de la chaîne : n'a pas de plafond, approuve toujours.
 * C'est le filet de sécurité qui garantit qu'aucune demande n'atteint la fin
 * de la chaîne sans réponse, quelle que soit sa longueur ou son ordre.
 */
public class DirectionGenerale extends ApprobateurFacture {

	@Override
	protected boolean peutApprouver(DemandeApprobation demande) {
		return true;
	}

	@Override
	protected ResultatApprobation approuver(DemandeApprobation demande) {
		return new ResultatApprobation(true, "Direction générale",
				"Facture approuvée par la Direction générale (aucun plafond).");
	}
}
