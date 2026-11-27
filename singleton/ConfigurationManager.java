/* Compiler avec : 
    javac singleton/ConfigurationManager.java
*/


package singleton;

// Singleton : garantit qu'une seule instance de cette classe existe
// dans toute l'application, et fournit un point d'accès global à celle-ci.
public class ConfigurationManager {

    // L'unique instance, créée une seule fois. "volatile" garantit
    // la visibilité correcte de l'instance entre threads (double-checked locking).
    private static volatile ConfigurationManager instance;

    private final java.util.Map<String, String> parametres = new java.util.HashMap<>();

    // Constructeur privé : personne d'autre que la classe elle-même
    // ne peut créer d'instance avec "new".
    private ConfigurationManager() {
        System.out.println("Initialisation de ConfigurationManager (une seule fois)");
        parametres.put("langue", "fr");
        parametres.put("theme", "sombre");
    }

    // Point d'accès global, thread-safe grâce au double-checked locking :
    // on n'entre dans le bloc synchronized que si l'instance n'existe pas encore,
    // ce qui évite le coût de la synchronisation sur les appels suivants.
    public static ConfigurationManager getInstance() {
        if (instance == null) {
            synchronized (ConfigurationManager.class) {
                if (instance == null) {
                    instance = new ConfigurationManager();
                }
            }
        }
        return instance;
    }

    public String getParametre(String cle) {
        return parametres.get(cle);
    }

    public void setParametre(String cle, String valeur) {
        parametres.put(cle, valeur);
    }
}
