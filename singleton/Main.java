/* Compiler/Executer avec : 
    javac singleton/Main.java
    java singleton.Main
*/

package singleton;

public class Main {
    public static void main(String[] args) {
        // Premier appel : déclenche la création de l'instance (message affiché).
        ConfigurationManager config1 = ConfigurationManager.getInstance();
        System.out.println("Langue : " + config1.getParametre("langue"));

        // Deuxième appel, ailleurs dans le code : récupère la même instance,
        // aucune nouvelle création (pas de message affiché à nouveau).
        ConfigurationManager config2 = ConfigurationManager.getInstance();
        config2.setParametre("langue", "en");

        System.out.println("Langue vue depuis config1 : " + config1.getParametre("langue"));
        System.out.println("Même instance ? " + (config1 == config2));
    }
}
