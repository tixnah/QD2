package adapter.techdistrib.paiement;

import adapter.techdistrib.modele.Client;
import adapter.techdistrib.modele.ResultatPaiement;

/**
 * Interface cible (Target) du patron Adapter.
 * C'est la SEULE interface que le processus de facturation de TechDistrib
 * manipule : peu importe le moyen de paiement réellement utilisé derrière.
 */
public interface MoyenPaiement {
	ResultatPaiement payer(Client client, double montantTTC);
}