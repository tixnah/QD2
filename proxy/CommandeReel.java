/* Compiler avec : 
    javac proxy/CommandeReel.java
*/

package proxy;

// Fichier CommandeReel.java
public class CommandeReel implements ICommande {

    public final void execute(String name) {
        System.out.print("\n\t" + this.getClass().getSimpleName() + " => J'execute " + name + " \n");
    }
}
