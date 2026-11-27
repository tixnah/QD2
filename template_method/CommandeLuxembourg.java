package template_method;

public class CommandeLuxembourg extends Commande {
	protected void calculeTva() {
		montantTva =  montantHt*0.17;
	}
}
