package chainofresponsability.approbation.niveaux;

import chainofresponsability.approbation.ApprobateurFacture;
import chainofresponsability.approbation.modele.DemandeApprobation;
import chainofresponsability.approbation.modele.ResultatApprobation;

/**
 * Factorise la logique commune aux trois premiers niveaux d'approbation :
 * chacun n'est caractérisé que par son nom et son plafond. DirectionGenerale
 * n'hérite volontairement PAS de cette classe : elle n'a pas de plafond, son
 * rôle est différent (dernier filet de sécurité, voir DirectionGenerale.java).
 */
public abstract class NiveauApprobation extends ApprobateurFacture {

	private final String nomNiveau;
	private final double plafond;

	protected NiveauApprobation(String nomNiveau, double plafond) {
		this.nomNiveau = nomNiveau;
		this.plafond = plafond;
	}

	@Override
	protected boolean peutApprouver(DemandeApprobation demande) {
		return demande.getMontant() <= plafond;
	}

	@Override
	protected ResultatApprobation approuver(DemandeApprobation demande) {
		return new ResultatApprobation(true, nomNiveau,
				"Facture approuvée par " + nomNiveau + " (plafond " + String.format("%.2f", plafond) + " EUR).");
	}
}
