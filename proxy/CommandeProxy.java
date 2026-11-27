/* Compiler avec : 
    javac proxy/CommandeProxy.java
*/

package proxy;

// Fichier CommandeProxy.java
public class CommandeProxy implements ICommande {

    private CommandeReel objetReel;

    public CommandeProxy() {
        this.objetReel = new CommandeReel();
    }

    public final void execute(String name) {
        System.out.print("\n");
        System.out.print(this.getClass().getSimpleName() + " => Avant invocation d'execute sur objetReel");
        objetReel.execute(name);
        System.out.print(this.getClass().getSimpleName() + " => Apres invocation d'execute sur objetReel \n");
    }
}
