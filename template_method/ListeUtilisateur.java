/* Compiler avec : 
	javac template_method/ListeUtilisateur.java
*/

package template_method;

import java.util.ArrayList;
import java.util.List;

public class ListeUtilisateur {

	public static void main(String[] args) {
		// On manipule toutes les commandes uniquement via le type
		// abstrait Commande : c'est le polymorphisme qui élimine
		// la répétition, pas un nouveau pattern à ajouter.
		List<Commande> commandes = new ArrayList<>();
		commandes.add(new CommandeFrance());
		commandes.add(new CommandeLuxembourg());

		for (Commande commande : commandes) {
			commande.setMontantHt(10000);
			commande.calculeMontantTtc();
			commande.affiche();
		}
	}
}

