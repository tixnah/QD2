# TP - Le patron de conception Builder appliqué à la création de factures

| | |
|---|---|
| **Public** | BUT Informatique, 2e année |
| **Langage et environnement** | Java, JDK 17, IDE au choix |
| **Pré-requis** | Programmation orientée objet, exceptions, collections, records, tests unitaires |
| **Domaine visé** | Patrons de conception, création d'objets complexes, immuabilité |
| **Fichiers fournis** | `Builder.java`, `Facture.java`, `Main.java` |
| **Livrables** | Code ajouté, tests JUnit 5, diagramme UML et court compte rendu |

## 1. Objectifs pédagogiques

À l'issue de ce TP, vous serez capable de :

- expliquer le problème résolu par le patron de conception Builder ;
- identifier les rôles de **produit** et de **builder concret** dans une implémentation Java ;
- utiliser une API fluide pour construire progressivement un objet complexe ;
- distinguer les paramètres obligatoires, optionnels et dotés d'une valeur par défaut ;
- centraliser les règles de validation au moment de la construction de l'objet ;
- expliquer comment une copie défensive et une collection non modifiable participent à l'immuabilité ;
- représenter l'implémentation fournie par un diagramme de classes UML ;
- écrire des tests unitaires portant sur le scénario nominal, les valeurs par défaut et les erreurs ;
- porter un regard critique sur les choix de visibilité et sur le point d'entrée d'une application Java.

## 2. Rappel : le patron de conception Builder

Le patron **Builder**, ou **Monteur**, est un patron de création. Il sert à construire un objet complexe étape par étape, sans imposer au code client un constructeur comportant de nombreux paramètres.

Une construction classique peut rapidement devenir difficile à lire :

```java
new Facture(
        "F-2026-001",
        "Laboratoire Robotique SAS",
        LocalDate.now(),
        lignes,
        new BigDecimal("0.20"),
        "12 rue de Rivoli, 75001 Paris"
);
```

Avec un builder fluide, chaque valeur est nommée par la méthode qui la reçoit :

```java
Facture facture = new Builder()
        .numero("F-2026-001")
        .client("Laboratoire Robotique SAS")
        .adresseLivraison("12 rue de Rivoli, 75001 Paris")
        .ajouterLigne("Jetson Orin Nano", 2, "249.00")
        .build();
```

Chaque méthode de configuration renvoie le builder courant avec `return this`. Les appels peuvent donc être chaînés. La méthode terminale `build()` vérifie l'état accumulé puis crée le produit final.

### 2.1 Les rôles du patron dans ce TP

| Rôle | Élément fourni | Responsabilité |
|---|---|---|
| **Produit** | `Facture` | Représente la facture construite et calcule les totaux |
| **Élément du produit** | `LigneFacture` | Représente une ligne de facture immuable |
| **Builder concret** | `Builder` | Accumule les données, fournit les valeurs par défaut et valide la construction |
| **Client** | `Main` | Décrit la facture voulue avec l'API fluide |
| **Director** | Absent | La séquence de construction est directement écrite par le client |

Cette implémentation est volontairement simple : elle ne comporte ni interface abstraite de builder ni objet `Director`. Ces éléments ne sont pas obligatoires pour bénéficier du patron.

## 3. Contexte : construire des factures lisibles et sûres

L'entreprise TechDistrib vend du matériel informatique. Une facture comporte :

- un numéro obligatoire ;
- un client obligatoire ;
- une date, initialisée par défaut à la date du jour ;
- au moins une ligne de facturation ;
- un taux de TVA, fixé par défaut à 20 % ;
- une adresse de livraison optionnelle.

Une ligne contient une désignation, une quantité et un prix unitaire hors taxes. La facture calcule son total hors taxes, le montant de TVA et le total toutes taxes comprises.

Le code fourni réalise déjà une première version fonctionnelle du builder. Votre travail consiste à l'étudier, à l'utiliser sans ambiguïté, à en modéliser la structure et à vérifier son comportement par des tests.

## 4. Consignes importantes sur les sources fournies

Les trois fichiers de référence `Builder.java`, `Facture.java` et `Main.java` doivent rester **inchangés** pendant le TP. Placez vos essais, votre lanceur compatible JDK 17 et vos tests dans de nouveaux fichiers.

### 4.1 Point d'entrée et JDK 17

Le fichier fourni déclare :

```java
public static void main() {
    // ...
}
```

Cette méthode est valide comme méthode Java ordinaire, mais elle n'est pas reconnue comme point d'entrée standard par le lanceur du **JDK 17**. En JDK 17, la forme attendue est :

```java
public static void main(String[] args) {
    // ...
}
```

Ne modifiez pas `Main.java`. Créez plutôt un fichier `LanceurJdk17.java` dans le même paquetage :

```java
package Builder;

public class LanceurJdk17 {
    public static void main(String[] args) {
        Main.main();
    }
}
```

Vous séparez ainsi le constat de compatibilité de l'étude du patron Builder. Des versions plus récentes de Java peuvent proposer d'autres formes de lancement, selon la version et l'activation éventuelle de fonctionnalités en préversion ; ce TP prend le JDK 17 comme référence.

### 4.2 Visibilité réelle du constructeur de `Facture`

Le commentaire de `Facture.java` annonce un « constructeur privé », alors que le code déclare :

```java
protected Facture(Builder b) {
    // ...
}
```

Il existe donc un écart entre le commentaire et le code : le constructeur est **`protected`**, pas `private`.

Dans cette version, `Facture` est aussi `final` et possède une visibilité de paquetage. Elle ne peut pas être sous-classée et n'est pas nommable directement depuis un autre paquetage. En pratique, son constructeur reste cependant accessible aux autres classes du paquetage `Builder`. Une visibilité `private` imposerait plus strictement le passage par le builder, mais nécessiterait une organisation différente du code, par exemple un builder imbriqué dans `Facture` ou une méthode de fabrique interne.

Vous devez signaler cet écart dans votre compte rendu et en expliquer les conséquences. Ne corrigez ni le commentaire ni le constructeur dans les fichiers fournis.

## 5. Travail demandé

### 5.1 Étape 1 - Préparer et exécuter le projet

1. Créez un projet utilisant le JDK 17.
2. Placez les trois fichiers fournis dans un répertoire correspondant au paquetage `Builder`.
3. Compilez les sources sans les modifier.
4. Essayez de lancer directement `Builder.Main` et relevez le message obtenu avec le JDK 17.
5. Ajoutez `LanceurJdk17.java` selon la section 4.1, puis lancez `Builder.LanceurJdk17`.
6. Conservez la sortie obtenue dans votre compte rendu.

Exemple en ligne de commande, depuis la racine contenant le dossier `Builder` :

```text
javac -d out Builder/Builder.java Builder/Facture.java Builder/Main.java Builder/LanceurJdk17.java
java -cp out Builder.LanceurJdk17
```

**Point de contrôle :** la facture affichée doit contenir le numéro, le client, l'adresse de livraison, deux lignes et les trois totaux HT, TVA et TTC.

### 5.2 Étape 2 - Lire le builder comme une machine à états

Complétez le tableau suivant dans votre compte rendu.

| Information | Champ du builder | Obligatoire ? | Valeur par défaut | Contrôle effectué |
|---|---|---:|---|---|
| Numéro | `numero` | Oui | Aucune | À déterminer |
| Client | `client` | Oui | Aucune | À déterminer |
| Date | `date` | Non | À déterminer | À déterminer |
| Lignes | `lignes` | Oui, au moins une | Liste vide | À déterminer |
| Taux de TVA | `tauxTva` | Non | À déterminer | À déterminer |
| Adresse de livraison | `adresseLivraison` | Non | `null` | À déterminer |

Répondez ensuite aux questions suivantes :

1. Pourquoi les méthodes `numero`, `client`, `date`, `tauxTva`, `adresseLivraison` et `ajouterLigne` renvoient-elles un `Builder` ?
2. À quel moment les champs obligatoires sont-ils vérifiés ?
3. Pourquoi `ajouterLigne` valide-t-elle immédiatement la quantité, alors que le numéro et le client sont validés dans `build()` ?
4. Que se passe-t-il si `tauxTva("abc")` ou `ajouterLigne(..., "prix")` est appelé ? Quelle classe déclenche l'exception ?
5. Pourquoi le code monétaire utilise-t-il `BigDecimal` plutôt que `double` ?
6. Le nom générique `Builder` exprime-t-il suffisamment le produit construit ? Proposez un nom plus explicite, sans renommer la classe fournie.

### 5.3 Étape 3 - Produire plusieurs factures avec l'API fluide

Créez une classe `MainEtudiant` dans le paquetage `Builder`, avec un point d'entrée compatible JDK 17. Construisez et affichez les factures suivantes.

#### Cas A - Facture minimale

- numéro : `F-2026-002` ;
- client : `IUT Informatique` ;
- une ligne : `Clavier mécanique`, quantité 3, prix unitaire HT `79.90` ;
- aucune adresse de livraison ;
- date et taux de TVA laissés à leur valeur par défaut.

#### Cas B - Facture personnalisée

- numéro : `F-2026-003` ;
- client : `Association Numérique` ;
- date fixée explicitement au 15 janvier 2026 ;
- taux de TVA fixé à `0.055` ;
- deux lignes de votre choix ;
- une adresse de livraison.

#### Cas C - Facture invalide

Tentez de construire séparément :

- une facture sans numéro ;
- une facture sans client ;
- une facture sans ligne ;
- une facture avec une quantité égale à zéro.

Pour chaque cas, indiquez :

- le type de l'exception ;
- le moment où elle est déclenchée ;
- le message obtenu ;
- la règle métier protégée.

N'utilisez pas un unique bloc `try/catch` autour de tous les cas : chaque erreur doit être observée indépendamment.

### 5.4 Étape 4 - Vérifier les calculs

Pour la facture du fichier `Main.java`, calculez manuellement les montants attendus :

| Calcul | Expression | Résultat attendu |
|---|---|---:|
| Première ligne HT | `2 x 249,00` | À compléter |
| Deuxième ligne HT | `1 x 399,90` | À compléter |
| Total HT | Somme des lignes | À compléter |
| TVA | `total HT x 0,20` | À compléter |
| Total TTC | `total HT + TVA` | À compléter |

Comparez ensuite vos résultats aux valeurs renvoyées par `totalHT()`, `totalTVA()` et `totalTTC()`.

**Attention :** `BigDecimal.equals` tient compte de la valeur **et** de l'échelle. Pour comparer des montants dont l'échelle peut différer, une assertion fondée sur `compareTo` est souvent plus adaptée.

### 5.5 Étape 5 - Analyser l'immuabilité du produit

La classe `Facture` cherche à produire un objet qui ne change plus après sa construction.

Repérez dans le code :

- les champs déclarés `final` ;
- l'utilisation d'une copie de la liste du builder ;
- l'utilisation de `Collections.unmodifiableList` ;
- le caractère immuable du record `LigneFacture` ;
- le caractère immuable de `BigDecimal` et de `LocalDate`.

Expliquez précisément la différence entre ces deux opérations :

```java
this.lignes = b.lignes;
```

et :

```java
this.lignes = Collections.unmodifiableList(new ArrayList<>(b.lignes));
```

Puis réalisez l'expérience suivante dans un test :

1. construisez un `Builder` avec une première ligne ;
2. appelez `build()` et conservez la facture obtenue ;
3. ajoutez une seconde ligne au même builder ;
4. vérifiez que le total de la facture déjà construite n'a pas changé.

Concluez sur l'utilité de la copie défensive.

## 6. Diagramme UML

Réalisez un diagramme de classes UML à partir des sources fournies. Il doit au minimum faire apparaître :

- `Main`, `Builder`, `Facture` et `LigneFacture` ;
- les attributs utiles et leur visibilité réelle ;
- les principales méthodes publiques ;
- la dépendance de création entre `Builder` et `Facture` ;
- le fait que `Builder` accumule des lignes ;
- le fait que `Facture` contient les lignes copiées ;
- les multiplicités pertinentes ;
- les stéréotypes `record`, `final` ou des notes équivalentes ;
- l'absence de `Director` dans l'implémentation fournie.

Le schéma suivant donne la structure générale attendue. Vous devez le compléter avec les types, les visibilités et les multiplicités exactes.

```text
Main ───── utilise ─────▶ Builder
                             │
                             │ build() crée
                             ▼
                          Facture
                             │
                             │ contient
                             ▼
                       LigneFacture
```

Votre diagramme doit représenter le constructeur tel qu'il existe réellement, donc avec la visibilité `protected`, même si le commentaire du fichier annonce un constructeur privé.

## 7. Tests unitaires avec JUnit 5

Créez `BuilderFactureTest.java` dans le paquetage `Builder`. Ce choix de paquetage est nécessaire pour manipuler directement `Facture`, qui n'est pas déclarée `public`.

Écrivez au minimum les tests suivants :

| Test | Comportement vérifié |
|---|---|
| Construction nominale | Une facture complète est créée sans exception |
| Calcul HT | La somme des lignes est correcte |
| Calcul de TVA | Le taux par défaut de 20 % est appliqué |
| Calcul TTC | Le total TTC est la somme du HT et de la TVA |
| Numéro absent | `build()` déclenche `IllegalStateException` |
| Client absent | `build()` déclenche `IllegalStateException` |
| Ligne absente | `build()` déclenche `IllegalStateException` |
| Quantité invalide | `ajouterLigne` déclenche `IllegalArgumentException` |
| Valeurs personnalisées | Une date et un taux de TVA explicites sont utilisés |
| Copie défensive | Modifier ensuite le builder ne modifie pas la facture construite |

Exemple de squelette, à compléter :

```java
package Builder;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class BuilderFactureTest {

    @Test
    void refuseUneFactureSansNumero() {
        Builder builder = new Builder()
                .client("Client test")
                .ajouterLigne("Produit", 1, "10.00");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                builder::build
        );

        assertEquals("Numéro obligatoire", exception.getMessage());
    }

    @Test
    void calculeLeTotalHt() {
        Facture facture = new Builder()
                .numero("TEST-001")
                .client("Client test")
                .date(LocalDate.of(2026, 1, 15))
                .ajouterLigne("Produit A", 2, "10.00")
                .ajouterLigne("Produit B", 1, "5.50")
                .build();

        BigDecimal attendu = new BigDecimal("25.50");
        assertEquals(0, attendu.compareTo(facture.totalHT()));
    }
}
```

Vos tests doivent être indépendants, lisibles et déterministes. Quand la date affichée compte dans le résultat, fixez-la explicitement au lieu de dépendre de `LocalDate.now()`.

## 8. Analyse critique

Rédigez une synthèse d'une page maximum répondant aux questions suivantes :

1. Quel problème de conception le builder résout-il ici ?
2. Quels paramètres sont obligatoires, optionnels ou dotés d'une valeur par défaut ?
3. Où se situe la validation et pourquoi ce choix est-il cohérent ?
4. Comment le code protège-t-il la facture contre les modifications ultérieures du builder ?
5. Quel est l'intérêt de l'API fluide pour la lisibilité du code client ?
6. Pourquoi n'y a-t-il pas de `Director` dans cet exemple ? Est-il nécessaire ?
7. Quelle conséquence a la signature `main()` avec le JDK 17 ?
8. Quelle différence observez-vous entre le commentaire « constructeur privé » et le constructeur `protected` ?
9. Quelles améliorations proposeriez-vous sans les appliquer aux sources fournies ?

Vous pouvez notamment discuter le nom `Builder`, la convention de nommage du paquetage `Builder`, la visibilité de `Facture`, le format des montants, la validation des chaînes et l'arrondi monétaire.

## 9. Pour aller plus loin - Bonus optionnels

### Bonus A - Ajouter un Director sans modifier le builder

Créez une classe `DirecteurFacture` qui propose des méthodes de construction réutilisables, par exemple :

```java
public final class DirecteurFacture {
    public Facture creerFactureMaterielStandard(
            String numero,
            String client
    ) {
        return new Builder()
                .numero(numero)
                .client(client)
                .ajouterLigne("Poste de travail", 1, "899.00")
                .ajouterLigne("Écran", 2, "189.00")
                .build();
    }
}
```

Expliquez ce que le Director apporte par rapport à l'utilisation directe du builder.

### Bonus B - Tester les limites monétaires

Ajoutez des tests portant sur :

- un prix à plusieurs décimales ;
- un taux de TVA personnalisé ;
- une quantité élevée ;
- la représentation textuelle des montants.

Expliquez ensuite où et selon quelle règle métier un arrondi devrait être appliqué dans une application réelle. Ne changez pas les sources fournies pour ce TP.

### Bonus C - Comparer avec d'autres solutions

Comparez brièvement le builder fourni avec :

- un constructeur télescopique ;
- plusieurs constructeurs surchargés ;
- des setters sur un objet mutable ;
- un builder imbriqué dans `Facture`.

Présentez les avantages et les limites de chaque solution dans un tableau.

## 10. Organisation suggérée du projet

```text
projet-builder-facturation/
├── src/
│   └── Builder/
│       ├── Builder.java              fichier fourni, non modifié
│       ├── Facture.java              fichier fourni, non modifié
│       ├── Main.java                 fichier fourni, non modifié
│       ├── LanceurJdk17.java         ajouté par l'étudiant
│       ├── MainEtudiant.java         ajouté par l'étudiant
│       └── DirecteurFacture.java     bonus éventuel
├── test/
│   └── Builder/
│       └── BuilderFactureTest.java
├── uml/
│   └── builder-facturation.pdf
└── RAPPORT.md
```

Si votre outil de construction utilise la structure Maven ou Gradle, adaptez les répertoires `src` et `test`, mais conservez le paquetage `Builder` afin de rester compatible avec les sources fournies.

## 11. Livrables attendus

Déposez une archive `.zip` ou un dépôt Git contenant :

- les trois fichiers Java fournis, inchangés ;
- `LanceurJdk17.java` ;
- `MainEtudiant.java` avec les scénarios demandés ;
- `BuilderFactureTest.java` et l'ensemble des tests ;
- le diagramme de classes UML, dans un format lisible ;
- `RAPPORT.md`, une page environ, avec le tableau d'analyse, les observations d'exécution et l'analyse critique ;
- un fichier `README.md` indiquant comment compiler, lancer et tester le projet avec le JDK 17.

Avant le dépôt, vérifiez que :

- le projet compile avec le JDK 17 ;
- le lancement passe par `LanceurJdk17` ou `MainEtudiant` ;
- tous les tests sont verts ;
- les fichiers fournis n'ont pas été modifiés ;
- le diagramme correspond au code réel, notamment pour la visibilité `protected` du constructeur.

## 12. Modalités d'évaluation

Le TP est noté sur 20 points selon le barème indicatif suivant.

| Critère d'évaluation | Points |
|---|---:|
| Mise en place, constat sur `main()` et lanceur compatible JDK 17 | 2 |
| Identification des rôles du Builder et analyse des données de construction | 3 |
| Utilisation correcte de l'API fluide dans les scénarios demandés | 3 |
| Analyse des validations, des exceptions et de l'immuabilité | 3 |
| Diagramme UML fidèle aux sources et aux visibilités réelles | 3 |
| Tests JUnit 5 : couverture, pertinence, indépendance et lisibilité | 4 |
| Compte rendu, recul critique et qualité des livrables | 2 |
| **Total** | **20** |

Les bonus peuvent rapporter jusqu'à **2 points compensatoires**, sans permettre de dépasser la note de 20/20. Ils ne compensent pas l'absence des livrables obligatoires.

## 13. Critères de réussite

Votre travail est réussi si vous êtes capable de montrer que :

- le code client décrit clairement la facture à construire ;
- les erreurs sont détectées à un moment prévisible ;
- la facture construite ne dépend plus des modifications ultérieures du builder ;
- le diagramme UML correspond au code, et non au commentaire ;
- le projet est réellement exécutable avec le JDK 17 grâce à un point d'entrée adapté ;
- les tests prouvent les comportements annoncés.
