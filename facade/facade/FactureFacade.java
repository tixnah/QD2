package facade.facade;

import facade.modele.Client;
import facade.modele.FactureResultat;
import facade.modele.LigneFacture;
import facade.soussysteme.ComptabiliteService;
import facade.soussysteme.EmailService;
import facade.soussysteme.GenerateurFacture;
import facade.soussysteme.RemiseService;
import facade.soussysteme.StockInsuffisantException;
import facade.soussysteme.StockService;
import facade.soussysteme.TaxeService;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Façade du sous-système de facturation.
 *
 * C'est l'unique point d'entrée que doit utiliser un client (module de caisse,
 * module de vente en ligne...) pour émettre une facture : il n'a pas besoin de
 * connaître ni d'orchestrer lui-même StockService, RemiseService, TaxeService,
 * GenerateurFacture, EmailService et ComptabiliteService.
 *
 * Les services sont injectés par constructeur (couplage faible, testabilité :
 * on peut fournir des doublures de test à la façade sans la modifier).
 */
public class FactureFacade {

	private final StockService stockService;
	private final RemiseService remiseService;
	private final TaxeService taxeService;
	private final GenerateurFacture generateurFacture;
	private final EmailService emailService;
	private final ComptabiliteService comptabiliteService;

	/** Compteur simple pour générer des références de facture lisibles (F-0001, F-0002...). */
	private final AtomicInteger compteur = new AtomicInteger(0);

	public FactureFacade(StockService stockService, RemiseService remiseService,
	                     TaxeService taxeService, GenerateurFacture generateurFacture,
	                     EmailService emailService, ComptabiliteService comptabiliteService) {
		this.stockService = stockService;
		this.remiseService = remiseService;
		this.taxeService = taxeService;
		this.generateurFacture = generateurFacture;
		this.emailService = emailService;
		this.comptabiliteService = comptabiliteService;
	}

	/**
	 * Émet une facture pour le client et les lignes de commande fournis.
	 *
	 * Orchestration (dans cet ordre précis) :
	 *   1. vérification du stock de chaque ligne (échec -> exception, rien d'autre ne se produit) ;
	 *   2. calcul du montant HT ;
	 *   3. calcul de la remise ;
	 *   4. calcul de la TVA (appliquée sur le montant HT net de remise) ;
	 *   5. génération du document de facture ;
	 *   6. envoi de la facture par courriel ;
	 *   7. enregistrement de l'écriture comptable ;
	 *   8. décrément du stock puis retour du résultat récapitulatif.
	 */
	public FactureResultat emettreFacture(Client client, List<LigneFacture> lignes)
			throws StockInsuffisantException {

		if (lignes == null || lignes.isEmpty()) {
			throw new IllegalArgumentException("Une facture doit comporter au moins une ligne.");
		}

		// 1. Vérification du stock : on contrôle TOUTES les lignes avant de rien engager.
		for (LigneFacture ligne : lignes) {
			boolean disponible = stockService.verifierDisponibilite(ligne.getArticle(), ligne.getQuantite());
			if (!disponible) {
				int dispo = stockService.getQuantiteDisponible(ligne.getArticle());
				throw new StockInsuffisantException(ligne.getArticle(), ligne.getQuantite(), dispo);
			}
		}

		// 2. Montant HT total
		double montantHT = lignes.stream().mapToDouble(LigneFacture::getMontantHT).sum();

		// 3. Remise
		double remise = remiseService.calculerRemise(client, montantHT);
		double montantHTNet = montantHT - remise;

		// 4. TVA (calculée sur le montant HT net de remise)
		double montantTVA = taxeService.calculerTVA(montantHTNet);

		double montantTTC = montantHTNet + montantTVA;

		// 5. Génération du document
		String reference = genererReference();
		String contenu = generateurFacture.genererFacture(reference, client, lignes,
				montantHT, remise, montantTVA, montantTTC);

		// 6. Envoi par courriel
		emailService.envoyerFacture(client.getEmail(), contenu);

		// 7. Écriture comptable
		comptabiliteService.enregistrerEcriture(reference, montantTTC);

		// 8. Mise à jour du stock, une fois la facturation actée
		for (LigneFacture ligne : lignes) {
			stockService.decrementer(ligne.getArticle(), ligne.getQuantite());
		}

		return new FactureResultat(reference, montantHT, remise, montantTVA, montantTTC, contenu);
	}

	private String genererReference() {
		return String.format("F-%04d", compteur.incrementAndGet());
	}
}
