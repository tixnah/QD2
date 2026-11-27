# TD Pattern

## Le patron de conception Template Method

Le patron de conception *Template Method* (méthode gabarit) a pour but de définir le squelette d'un algorithme dans une méthode d'une classe abstraite, tout en laissant aux sous-classes le soin de redéfinir certaines étapes de cet algorithme sans en changer la structure globale.

La classe abstraite fixe l'ordre des opérations dans une méthode dite *template*. Certaines de ces opérations sont déclarées `abstract` : elles ne sont pas implémentées dans la classe abstraite, mais chaque sous-classe concrète doit fournir sa propre version. Le reste du code, celui qui est commun à toutes les sous-classes, n'est écrit qu'une seule fois, dans la classe abstraite.

Ce patron est très utile lorsque plusieurs traitements partagent la même structure générale mais diffèrent sur un ou plusieurs points précis. Il évite la duplication de code et respecte le principe ouvert/fermé (*Open/Closed*) : on peut ajouter de nouvelles variantes de l'algorithme sans modifier le code existant, simplement en ajoutant de nouvelles sous-classes.

```mermaid
classDiagram
    class Commande {
        <<abstract>>
        #double montantHt
        #double montantTva
        #double montantTtc
        +setMontantHt(double)
        +calculeMontantTtc()
        #calculeTva()*
        +affiche()
    }
    class CommandeFrance {
        #calculeTva()
    }
    class CommandeLuxembourg {
        #calculeTva()
    }
    Commande <|-- CommandeFrance
    Commande <|-- CommandeLuxembourg
```

Exemple du Template Method dans un contexte de gestion de commandes :

Chaque commande doit calculer son montant TTC à partir de son montant HT et de la TVA applicable. Le calcul du montant TTC (`montantHt + montantTva`) est identique quel que soit le pays, c'est la partie commune, écrite une seule fois dans `Commande`. En revanche, le taux de TVA dépend du pays — c'est la partie variable, que chaque sous-classe doit fournir via `calculeTva()`.

### Commande.java

```java
public abstract class Commande {
	protected double montantHt;
	protected double montantTva;
	protected double montantTtc;

	protected abstract void calculeTva();

	public void calculeMontantTtc() {
		this.calculeTva();
		montantTtc = montantHt + montantTva;
	}

	public void setMontantHt(double montantHt) {
		this.montantHt = montantHt;
	}

	public void affiche() {
		System.out.println("Commande");
		System.out.println("Montant HT " + montantHt);
		System.out.println("Montant TTC " + montantTtc);
	}
}
```

### CommandeFrance.java

```java
public class CommandeFrance extends Commande {
	protected void calculeTva() {
		montantTva = montantHt * 0.20;
	}
}
```

### CommandeLuxembourg.java

```java
public class CommandeLuxembourg extends Commande {
	protected void calculeTva() {
		montantTva = montantHt * 0.17;
	}
}
```

### Utilisateur.java (version de départ)

```java
public class Utilisateur {

	public static void main(String[] args) {
		Commande commandeFrance = new CommandeFrance();
		commandeFrance.setMontantHt(10000);
		commandeFrance.calculeMontantTtc();
		commandeFrance.affiche();


		Commande commandeLuxembourg = new CommandeLuxembourg();
		commandeLuxembourg.setMontantHt(10000);
		commandeLuxembourg.calculeMontantTtc();
		commandeLuxembourg.affiche();
	}

}
```

## Travail demandé

### 1. Identifier les rôles du patron

En vous appuyant sur le code fourni, associez chaque classe à son rôle dans le patron Template Method :

- quelle classe joue le rôle de la classe abstraite (*AbstractClass*) ?
- quelle méthode joue le rôle de la méthode gabarit (*templateMethod*) ?
- quelles classes jouent le rôle des classes concrètes (*ConcreteClass*) ?

**Réponse :**

- La classe abstraite (*AbstractClass*) est `Commande`. Elle contient le comportement commun aux commandes ainsi que la définition abstraite de `calculeTva()`.
- La méthode gabarit (*templateMethod*) est `calculeMontantTtc()`. Elle appelle `calculeTva()` puis calcule `montantTtc = montantHt + montantTva`.
- Les classes concrètes (*ConcreteClass*) sont `CommandeFrance` et `CommandeLuxembourg`. Elles redéfinissent la méthode abstraite `calculeTva()` en appliquant respectivement une TVA de 20 % et de 17 %.

### 2. Étendre le patron

Sans modifier `Commande.java` ni `Utilisateur.java`, ajoutez une nouvelle classe `CommandeBelgique` gérant un taux de TVA de 21 %. Vérifiez que le patron Template Method permet cet ajout sans toucher au code existant.

### 3. Corriger la répétition dans `Utilisateur.java`

La méthode `main()` répète la même séquence d'instructions (`setMontantHt`, `calculeMontantTtc`, `affiche`) pour chaque commande. Modifiez `Utilisateur.java` pour éliminer cette répétition, en utilisant une collection de `Commande` (par exemple une `List<Commande>`) parcourue par une boucle, plutôt que du code dupliqué pour chaque pays. Intégrez la commande `CommandeBelgique` créée à l'étape précédente dans cette collection.

### 4. Question de réflexion

Pourquoi est-il possible de manipuler des objets `CommandeFrance`, `CommandeLuxembourg` et `CommandeBelgique` de manière uniforme dans la boucle de `Utilisateur.java`, sans jamais tester leur type concret ? Quel principe de programmation orientée objet cela illustre-t-il ?

**Réponse :** Les trois classes héritent de `Commande`, donc chaque objet concret peut être stocké dans une variable de type `Commande` et traité de la même façon dans la boucle. Lors de l'appel à `calculeMontantTtc()`, la méthode `calculeTva()` redéfinie dans la classe concrète de l'objet est appelée automatiquement. Cela illustre le **polymorphisme** (liaison dynamique) : une même interface permet d'exécuter un comportement adapté à chaque type concret, sans vérifier son type.

## Résultat attendu

```
Commande
Montant HT 10000.0
Montant TTC 12000.0
Commande
Montant HT 10000.0
Montant TTC 11700.0
Commande
Montant HT 10000.0
Montant TTC 12100.0
```
