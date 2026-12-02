package adapter.techdistrib.paiement.adapter;

import adapter.techdistrib.modele.Client;
import adapter.techdistrib.modele.ResultatPaiement;
import adapter.techdistrib.paiement.MoyenPaiement;
import adapter.techdistrib.paiement.externe.BanquePartenaireAPI;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adaptateur d'OBJET (composition, pas d'héritage) : implémente l'interface
 * cible MoyenPaiement et délègue à une instance de BanquePartenaireAPI
 * (l'Adaptee), en convertissant au passage les types, les paramètres et la
 * sémantique du résultat.
 *
 * BanquePartenaireAPI n'est jamais modifiée : c'est bien l'adaptateur qui
 * s'adapte à elle, et non l'inverse.
 */
public class AdaptateurBanquePartenaire implements MoyenPaiement {

	private final BanquePartenaireAPI banquePartenaireAPI;
	private final AtomicInteger compteur = new AtomicInteger(0);

	public AdaptateurBanquePartenaire(BanquePartenaireAPI banquePartenaireAPI) {
		this.banquePartenaireAPI = banquePartenaireAPI;
	}

	@Override
	public ResultatPaiement payer(Client client, double montantTTC) {
		// 1. conversion du montant : euros (double) -> centimes (long)
		//    Math.round plutôt qu'un cast pour éviter les erreurs d'arrondi
		//    binaire (ex. 10.005 * 100 peut donner 1000.4999999999999 en double).
		long montantEnCentimes = Math.round(montantTTC * 100);

		// 2. conversion du client : objet Client -> simple identifiant String
		String idClient = client.getEmail();

		// 3. appel de l'Adaptee avec sa propre signature
		int codeStatut = banquePartenaireAPI.initierTransaction(idClient, montantEnCentimes);

		// 4. interprétation du code de statut renvoyé
		String libelle = banquePartenaireAPI.getLibelleStatut(codeStatut);
		boolean reussi = (codeStatut == 0);

		// 5. construction d'un ResultatPaiement cohérent avec l'interface cible
		String reference = reussi ? "BP-" + String.format("%04d", compteur.incrementAndGet()) : null;
		return new ResultatPaiement(reussi, reference, libelle);
	}
}
