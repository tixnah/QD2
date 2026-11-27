/* Compiler/Executer avec : 
	javac proxy/Main.java
	java proxy.Main
*/

package proxy;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Création d'un objet CommandeReel
        System.out.print("utilisation directe de CommandeReel :");
        CommandeReel cr = new CommandeReel();
        cr.execute("Valider");

        // Création d'un objet CommandeProxy
        System.out.println();
        System.out.print("\nUtilisation d'un objet CommandeProxy :");
        CommandeProxy cp = new CommandeProxy();
        cp.execute("Commander");

        System.out.println();
        System.out.print("\nRemplissage d'une collection de commandes :");
        System.out.println();

        List<ICommande> commandes = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            ICommande cmd;
            if (i % 2 == 0) {
                cmd = new CommandeReel();
            } else {
                cmd = new CommandeProxy();
            }

            System.out.print("\n* Ajout de la commande n°" + (i + 1));
            System.out.println();

            commandes.add(cmd);
        }

        System.out.print("\n\n Traitement des commandes \n");
        System.out.println();

        // Manipulation de CommandeReel et de CommandeProxy de manière transparente,
        // uniquement via l'interface ICommande.
        for (int i = 0; i < 6; i++) {
            System.out.print("\n* Lancement de la facturation de la commande n°" + (i + 1) + " :");
            System.out.println();
            commandes.get(i).execute("Facturer");
            System.out.println();
        }
    }
}
