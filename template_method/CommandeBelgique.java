/* Compiler avec :
	javac template_method/CommandeBelgique.java
*/

package template_method;

public class CommandeBelgique extends Commande {
	protected void calculeTva() {
		montantTva = montantHt * 0.21;
	}
}
