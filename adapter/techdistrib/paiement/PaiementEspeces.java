package adapter.techdistrib.paiement;

import adapter.techdistrib.modele.Client;
import adapter.techdistrib.modele.ResultatPaiement;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implémentation native de MoyenPaiement (section 4.2 de l'énoncé) : sert de
 * référence pour vérifier que l'interface cible est correctement définie
 * avant d'attaquer la partie adaptateur. N'a besoin d'aucune adaptation
 * puisqu'elle est écrite directement contre MoyenPaiement.
 */
public class PaiementEspeces implements MoyenPaiement {

	private final AtomicInteger compteur = new AtomicInteger(0);

	@Override
	public ResultatPaiement payer(Client client, double montantTTC) {
		String reference = "ESP-" + String.format("%04d", compteur.incrementAndGet());
		return new ResultatPaiement(true, reference,
				"Paiement en espèces de " + String.format("%.2f", montantTTC) + " EUR encaissé.");
	}
}
