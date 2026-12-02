package facade;

import facade.facade.FactureFacade;
import facade.modele.Article;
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

/**
 * Classe cliente de démonstration (section 4.4 de l'énoncé).
 *
 * Remarque importante : cette classe n'appelle JAMAIS directement StockService,
 * RemiseService, TaxeService, GenerateurFacture, EmailService ou ComptabiliteService.
 * Elle ne connaît que FactureFacade — c'est tout l'intérêt du patron.
 */
public class Main {

	public static void main(String[] args) {

		// 1. Construction des services du sous-système et de la façade.
		StockService stockService = new StockService();
		RemiseService remiseService = new RemiseService();
		TaxeService taxeService = new TaxeService();
		GenerateurFacture generateurFacture = new GenerateurFacture();
		EmailService emailService = new EmailService();
		ComptabiliteService comptabiliteService = new ComptabiliteService();

		FactureFacade facade = new FactureFacade(stockService, remiseService, taxeService,
				generateurFacture, emailService, comptabiliteService);

		// Catalogue et stock de démonstration
		Article ordinateur = new Article("REF-001", "Ordinateur portable Pro 15\"", 899.00);
		Article souris = new Article("REF-002", "Souris sans fil", 24.90);
		Article ecran = new Article("REF-003", "Écran 27\" 4K", 349.00);

		stockService.approvisionner(ordinateur, 5);
		stockService.approvisionner(souris, 20);
		stockService.approvisionner(ecran, 0); // volontairement en rupture pour le scénario 3

		Client clientFidele = new Client("Julie Martin", "julie.martin@example.com", true);
		Client clientStandard = new Client("Karim Benali", "karim.benali@example.com", false);

		// 2. Cas nominal : commande valide, client fidèle.
		System.out.println(">>> Scénario 1 : commande valide, client fidèle\n");
		try {
			List<LigneFacture> commande1 = List.of(
					new LigneFacture(ordinateur, 1),
					new LigneFacture(souris, 2)
			);
			FactureResultat resultat1 = facade.emettreFacture(clientFidele, commande1);
			System.out.println(resultat1);
		} catch (StockInsuffisantException e) {
			System.out.println("Facturation impossible : " + e.getMessage());
		}

		// 2 bis. Cas nominal : commande valide, client standard (pas de remise).
		System.out.println(">>> Scénario 2 : commande valide, client standard (sans remise)\n");
		try {
			List<LigneFacture> commande2 = List.of(
					new LigneFacture(souris, 3)
			);
			FactureResultat resultat2 = facade.emettreFacture(clientStandard, commande2);
			System.out.println(resultat2);
		} catch (StockInsuffisantException e) {
			System.out.println("Facturation impossible : " + e.getMessage());
		}

		// 3. Cas d'erreur : rupture de stock sur l'écran.
		System.out.println(">>> Scénario 3 : rupture de stock (article indisponible)\n");
		try {
			List<LigneFacture> commande3 = List.of(
					new LigneFacture(ecran, 1)
			);
			FactureResultat resultat3 = facade.emettreFacture(clientStandard, commande3);
			System.out.println(resultat3);
		} catch (StockInsuffisantException e) {
			System.out.println("Facturation impossible : " + e.getMessage());
		}
	}
}
