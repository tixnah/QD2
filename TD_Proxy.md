# TD Pattern

## Le patron de conception Proxy

Le patron de conception a pour but d'enrichir le comportement d'un objet tout en conservant les interfaces qu'il expose. Cela permet d'ajouter des comportements spécifiques sans remettre en cause l'ensemble des traitements existants ni la définition des classes existantes.

Le Proxy fait partie des patrons de conception de comportement car il facilite les relations entre les objets.

Ce patron est très utile pour la gestion uniforme des ressources hétérogènes. Il est l'outil idéal pour faciliter des transitions d'architectures en conservant la compatibilité des traitements entre deux systèmes.

![Diagramme UML du patron Proxy](diag_proxy.png)

Exemple du Proxy dans un environnement de gestion de commandes :

Il est possible de gérer des objets de type *CommandeReel* et *CommandeProxy* de manière homogène en passant par *ICommande* commun aux deux classes. Le programme se décompose en deux parties :

- Création une fois sur deux d'un objet de type *CommandeReel* ou de type *CommandeProxy*.
- Manipulation de l'ensemble des objets via la méthode *execute()* de l'interface *ICommande* de manière indépendante du type réel de l'objet.

### ICommande.java

```java
// Fichier ICommande.java
public interface ICommande {
    void execute(String name);
}
```

### CommandeReel.java

```java
// Fichier CommandeReel.java
public class CommandeReel implements ICommande {

    public final void execute(String name) {
        System.out.print("\n\t" + this.getClass().getSimpleName() + " => J'execute " + name + " \n");
    }
}
```

### CommandeProxy.java

```java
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
```

### Main.java

```java
// Fichier Main.java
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
```

### Résultat de Main.java

```
utilisation directe de CommandeReel :
	CommandeReel => J'execute Valider

Utilisation d'un objet CommandeProxy :
CommandeProxy => Avant invocation d'execute sur objetReel
	CommandeReel => J'execute Commander
CommandeProxy => Apres invocation d'execute sur objetReel

Remplissage d'une collection de commandes :
* Ajout de la commande n°1
* Ajout de la commande n°2
* Ajout de la commande n°3
* Ajout de la commande n°4
* Ajout de la commande n°5
* Ajout de la commande n°6

Traitement des commandes

* Lancement de la facturation de la commande n°1 :
	CommandeReel => J'execute Facturer

* Lancement de la facturation de la commande n°2 :
CommandeProxy => Avant invocation d'execute sur objetReel
	CommandeReel => J'execute Facturer
CommandeProxy => Apres invocation d'execute sur objetReel

* Lancement de la facturation de la commande n°3 :
	CommandeReel => J'execute Facturer

* Lancement de la facturation de la commande n°4 :
CommandeProxy => Avant invocation d'execute sur objetReel
	CommandeReel => J'execute Facturer
CommandeProxy => Apres invocation d'execute sur objetReel

* Lancement de la facturation de la commande n°5 :
	CommandeReel => J'execute Facturer

* Lancement de la facturation de la commande n°6 :
CommandeProxy => Avant invocation d'execute sur objetReel
	CommandeReel => J'execute Facturer
CommandeProxy => Apres invocation d'execute sur objetReel
```

## Intérêt du Proxy  

L'intérêt du Proxy, c'est qu'il te permet d'intercaler un intermédiaire entre le client et l'objet réel, sans que le client s'en rende compte puisque les deux implémentent la même interface (ICommande dans l'exemple), le code appelant manipule l'un ou l'autre exactement de la même façon.

Concrètement, ça sert dans plusieurs cas classiques :

Le contrôle d'accès (proxy de protection) : le proxy vérifie des droits ou des permissions avant de laisser passer l'appel vers l'objet réel, utile pour restreindre qui peut exécuter une opération sensible.

Le chargement paresseux (proxy virtuel) : l'objet réel est coûteux à créer (connexion réseau, gros fichier, calcul lourd), donc le proxy ne l'instancie qu'au moment où on en a vraiment besoin, plutôt qu'au démarrage.

L'ajout de comportement transversal, comme dans ton exemple : le proxy peut logger, chronométrer, mettre en cache le résultat, ou faire de la validation, avant et après avoir délégué à l'objet réel, sans toucher au code de CommandeReel.

L'accès à distance (proxy distant) : le proxy représente localement un objet qui vit ailleurs (autre processus, autre machine), et cache toute la complexité réseau derrière un appel de méthode qui a l'air local.

Le principe commun à tous ces cas : le client ne dépend que de l'interface, jamais de l'implémentation concrète. Ça respecte le principe ouvert/fermé : on peut ajouter des proxys avec de nouveaux comportements sans modifier ni CommandeReel, ni le code qui utilise ICommande. C'est exactement ce que montre la boucle de ton CommandeProxyTest : elle traite indifféremment des CommandeReel et des CommandeProxy dans la même collection, sans jamais tester leur type.