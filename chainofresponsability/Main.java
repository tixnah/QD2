package chainofresponsability;

import chainofresponsability.approbation.ApprobateurFacture;
import chainofresponsability.approbation.modele.DemandeApprobation;
import chainofresponsability.approbation.modele.ResultatApprobation;
import chainofresponsability.approbation.niveaux.AgentComptable;
import chainofresponsability.approbation.niveaux.DirecteurFinancier;
import chainofresponsability.approbation.niveaux.DirectionGenerale;
import chainofresponsability.approbation.niveaux.ResponsableComptable;

/**
 * Classe cliente de démonstration (section 4.5 de l'énoncé).
 *
 * Point essentiel : le code qui soumet une demande (premierMaillon.traiter(demande))
 * ne change JAMAIS selon le montant. C'est la chaîne, construite une seule
 * fois, qui détermine quel niveau finit par traiter chaque demande.
 */
public class Main {

	public static void main(String[] args) {

		// 1. Construction de la chaîne : agent → responsable → directeur → direction générale
		ApprobateurFacture agent = new AgentComptable();
		ApprobateurFacture responsable = new ResponsableComptable();
		ApprobateurFacture directeur = new DirecteurFinancier();
		ApprobateurFacture direction = new DirectionGenerale();

		agent.setSuccesseur(responsable);
		responsable.setSuccesseur(directeur);
		directeur.setSuccesseur(direction);

		ApprobateurFacture premierMaillon = agent;

		// 2. Soumission de plusieurs demandes de montants différents
		DemandeApprobation demande1 = new DemandeApprobation("F-1001", "Papeterie Duval", 300.00, "Fournitures de bureau");
		DemandeApprobation demande2 = new DemandeApprobation("F-1002", "Matériel Pro SARL", 3000.00, "Câblage réseau");
		DemandeApprobation demande3 = new DemandeApprobation("F-1003", "GrossisteInfo", 15000.00, "Lot de 20 ordinateurs portables");
		DemandeApprobation demande4 = new DemandeApprobation("F-1004", "BâtiTech Construction", 50000.00, "Aménagement du nouvel entrepôt");

		for (DemandeApprobation demande : new DemandeApprobation[]{demande1, demande2, demande3, demande4}) {
			System.out.println("\n>>> Demande " + demande.getReference() + " : "
					+ String.format("%.2f", demande.getMontant()) + " EUR (" + demande.getFournisseur() + ")");
			ResultatApprobation resultat = premierMaillon.traiter(demande);
			System.out.println("Résultat : " + resultat);
		}
	}
}
