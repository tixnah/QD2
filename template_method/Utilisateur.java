/* Compiler/Executer avec : 
	javac template_method/Utilisateur.java
	java template_method.Utilisateur
*/

package template_method;

import java.util.ArrayList;
import java.util.List;

public class Utilisateur {

	public static void main(String[] args) {
		// On manipule toutes les commandes uniquement via le type
		// abstrait Commande : c'est le polymorphisme qui élimine
		// la répétition, pas un nouveau pattern à ajouter.
		List<Commande> commandes = new ArrayList<>();
		commandes.add(new CommandeFrance());
		commandes.add(new CommandeLuxembourg());
		commandes.add(new CommandeBelgique());

		for (Commande commande : commandes) {
			commande.setMontantHt(10000);
			commande.calculeMontantTtc();
			commande.affiche();
		}
	}

}
