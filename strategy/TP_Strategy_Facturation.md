# TP - Le patron de conception Strategy appliqué à une commande

| | |
|---|---|
| **Public** | BUT Informatique, 2e année |
| **Langage et environnement** | Java, JDK 17, JUnit 5 |
| **Prérequis** | Interfaces, composition, expressions lambda et bases des tests unitaires |
| **Sources fournies** | Archive `strategy.zip`, paquetage `strategy` |
| **Livrables** | Code ajouté, tests, diagramme UML et court compte rendu |

## 1. Pourquoi utiliser Strategy ?

Un site marchand calcule le prix d’une commande en deux étapes. Il applique d’abord une remise, puis ajoute des frais de livraison. Les règles changent selon la promotion en cours et le mode de livraison choisi par l’acheteur. Avec trois remises et trois modes de livraison, neuf combinaisons sont déjà possibles.

On pourrait coder chaque variante avec des conditions dans `Commande.totalHT()`. À chaque nouvelle promotion ou option de livraison, il faudrait alors revenir modifier cette méthode, qui coordonne déjà les calculs. Le patron **Strategy**, ou **Stratégie**, permet de confier chaque règle à un objet spécialisé derrière une interface commune. La commande garde la même méthode de calcul et délègue chacune des deux étapes aux objets qu’on lui fournit.

Dans le programme, passer de la livraison express au retrait en magasin se résume à appeler `commande.setLivraison(new RetraitMagasin())`. La même commande conserve ses articles et sa remise. On peut aussi tester le tarif du retrait directement, sans créer de commande. Pour deux règles simples et stables, une condition peut rester plus lisible. Strategy devient intéressant quand les variantes évoluent, se combinent ou doivent être choisies à l’exécution.

## 2. Objectifs pédagogiques

À l’issue du TP, vous serez capable de :

- identifier le contexte, les interfaces de stratégie, les stratégies concrètes et le code client ;
- suivre la délégation d’un calcul entre ces éléments ;
- remplacer une stratégie à l’exécution, y compris par une expression lambda ;
- ajouter une variante en respectant le contrat d’une interface existante ;
- vérifier les règles métier, les valeurs limites et l’ordre des calculs par des tests.

## 3. Rappel et contexte métier

Strategy est un **patron comportemental**. Il définit une famille d’algorithmes interchangeables pour une même opération. Dans le code fourni, la classe `Commande` utilise deux familles indépendantes.

| Rôle | Élément du code | Responsabilité |
|---|---|---|
| Contexte | `Commande` | Calcule le sous-total et le poids total, puis délègue la remise et la livraison |
| Interface de stratégie | `StrategieRemise` | `appliquer(montantHT)` renvoie le **montant après remise** |
| Stratégies de remise | `SansRemise`, `RemisePourcentage`, `RemiseSeuil` | Appliquent les règles de chaque promotion |
| Interface de stratégie | `StrategieLivraison` | `frais(poidsKg, montantHT)` renvoie les **frais à ajouter** |
| Stratégies de livraison | `LivraisonStandard`, `LivraisonExpress`, `RetraitMagasin` | Calculent les frais pour chaque mode |
| Code client | `Main` | Construit la commande, choisit les stratégies et affiche les résultats |

Chaque ligne de commande fournit un prix HT et un poids **unitaires**. Le calcul du sous-total et celui du poids total multiplient ces valeurs par la quantité. Les deux stratégies initiales sont `SansRemise` et `LivraisonStandard`.

~~~text
Quantités × prix unitaires → Sous-total HT → Stratégie de remise → Montant remisé
                                                                        │
Quantités × poids unitaires → Poids total ───────────────────┐          │
                                                            ▼          ▼
                                                         Stratégie de livraison
                                                                    │
                                    Total HT = Montant remisé + Frais calculés
~~~

La livraison standard coûte 4,90 € et devient gratuite à partir de **100 € après remise**, seuil inclus. L’express coûte **9,90 € + 1,50 € par kg**. Le retrait en magasin est gratuit.

## 4. Travail demandé

Conservez les dix fichiers Java fournis comme point de départ. Ajoutez vos démonstrations, votre stratégie et vos tests dans de nouveaux fichiers portant la déclaration `package strategy;`.

### 4.1 Exécuter le programme de référence

Décompressez l’archive. Depuis le répertoire qui contient le dossier `strategy`, compilez et lancez la démonstration. La méthode `main(String[] args)` est directement utilisable avec le JDK 17.

~~~text
javac -encoding UTF-8 -d out strategy/*.java
java -cp out strategy.Main
~~~

Recalculez les cinq totaux à la main. Complétez le tableau dans votre compte rendu et comparez-le à la sortie du programme. Avec les deux articles de `Main`, vous devez obtenir un sous-total de **338,90 €** et un poids total de **0,8 kg**.

| Scénario | Montant après remise | Frais de livraison | Total HT |
|---|---:|---:|---:|
| Standard sans remise | À calculer | À calculer | À vérifier |
| Standard avec 10 % de remise | À calculer | À calculer | À vérifier |
| Express avec 25 € de remise dès 300 € | À calculer | À calculer | À vérifier |
| Retrait en magasin avec la même remise au seuil | À calculer | À calculer | À vérifier |
| Remise fixe de 5 € par lambda, toujours avec retrait | À calculer | À calculer | À vérifier |

### 4.2 Lire les contrats et suivre les appels

1. Dans `Commande.totalHT()`, repérez la valeur transmise à chaque stratégie et celle que la méthode récupère.
2. Dans `RemisePourcentage`, repérez la valeur arrondie, la précision et le mode d’arrondi. Expliquez l’intérêt de `new BigDecimal("4.90")` pour représenter un montant décimal.
3. Dans `RemiseSeuil`, déterminez le résultat pour un montant de 299,99 €, puis de 300,00 €, avec une remise de 25 € dès 300 €.
4. Dans `Main`, repérez où les stratégies concrètes sont choisies. Expliquez pourquoi une lambda peut être utilisée comme `StrategieRemise`.

### 4.3 Changer la remise à l’exécution

Créez une classe `MainEtudiant` avec un point d’entrée standard.

1. Ajoutez à une commande deux unités d’un article à 55,00 € HT et 0,60 kg par unité. Gardez les stratégies par défaut et affichez le total.
2. Sur la même commande, appliquez une remise de 10 % et affichez le nouveau total en conservant la livraison standard.
3. Remplacez ensuite la livraison standard par le retrait en magasin, puis affichez le total.
4. Calculez la différence entre les trois résultats. Expliquez pourquoi une remise peut rendre la livraison standard payante. Relevez l’impact de la quantité sur le poids de la commande.

### 4.4 Ajouter un mode de livraison

Créez `LivraisonPointRelais.java`, qui implémente `StrategieLivraison`. Le tarif est de **3,50 € jusqu’à 2 kg inclus** et de **6,00 € au-delà**. Le montant HT n’intervient pas dans ce tarif.

- Sélectionnez cette nouvelle stratégie avec `setLivraison` dans `MainEtudiant`.
- Montrez qu’elle fonctionne avec la remise en cours, puis avec une autre remise.
- Expliquez quelles classes permettent l’ajout de cette variante sans éditer `Commande`. Reliez votre réponse au principe ouvert/fermé appliqué à l’ajout d’un mode de livraison.

## 5. Diagramme UML

Réalisez un diagramme de classes représentant le programme fourni et votre extension. Le schéma ci-dessous montre les deux associations à compléter.

~~~mermaid
classDiagram
    class Commande
    class StrategieRemise {
        <<interface>>
    }
    class StrategieLivraison {
        <<interface>>
    }
    Commande --> "1" StrategieRemise : remise
    Commande --> "1" StrategieLivraison : livraison
~~~

Ajoutez les signatures de `appliquer`, `frais`, `setRemise`, `setLivraison` et `totalHT`. Reliez chaque classe concrète à son interface par une relation de **réalisation**. Indiquez la dépendance de `Main` envers `Commande` et les stratégies qu’elle instancie. Ajoutez le record privé `Ligne` et l’association qui permet à une commande de contenir de zéro à plusieurs lignes.

Dans ce schéma, la multiplicité `1` représente la configuration attendue pour calculer un total. Vérifiez dans le code si les méthodes de configuration imposent cette règle, puis indiquez votre conclusion dans le compte rendu.

## 6. Tests avec JUnit 5

Placez vos tests dans le paquetage `strategy` pour accéder aux classes à visibilité de paquetage. Configurez JUnit 5 dans votre projet ou utilisez le lanceur de tests de votre IDE. Vérifiez à la fois les stratégies isolées et leur combinaison au sein de `Commande`.

| Cible | Entrée | Valeur attendue |
|---|---|---:|
| `RemisePourcentage` à 10 % | 19,95 € HT | 17,95 € après remise. Le montant de la remise, 1,995 €, est arrondi à 2,00 €. |
| `RemiseSeuil("300", "25")` | 299,99 €, puis 300,00 € HT | 299,99 €, puis 275,00 € |
| `LivraisonStandard` | 99,99 €, puis 100,00 € après remise | 4,90 €, puis 0 € |
| `LivraisonExpress` | 0,8 kg | 11,10 € |
| `LivraisonPointRelais` | 2,00 kg, puis 2,01 kg | 3,50 €, puis 6,00 € |
| `Commande` avec remise de 10 % et livraison standard | 110,00 € de sous-total | 103,90 € au total, dont 4,90 € de livraison |
| `Commande` avec express, puis retrait | 2 unités à 55,00 € et 0,60 kg chacune, sans remise | 121,70 € en express, puis 110,00 € en retrait sur la même commande |

Exemple de test de frontière à reprendre dans `StrategieLivraisonTest.java`. Pour comparer deux montants, `compareTo` accepte des échelles différentes, comme `0` et `0.00`.

~~~java
package strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class StrategieLivraisonTest {
    @Test
    void livraisonStandardGratuiteAuSeuil() {
        StrategieLivraison livraison = new LivraisonStandard();

        BigDecimal frais = livraison.frais(
                new BigDecimal("0.8"), new BigDecimal("100.00"));

        assertEquals(0, BigDecimal.ZERO.compareTo(frais));
    }
}
~~~

## 7. Analyse et bonus

Dans votre compte rendu, justifiez l’intérêt des deux interfaces séparées. Appuyez votre explication sur le cas où une remise fait passer la commande sous le seuil de gratuité. Indiquez aussi dans quelle situation un simple `if` suffirait.

**Bonus optionnel.** Créez une stratégie `RemisePlafonnee` qui applique un pourcentage en limitant le montant de la réduction à un plafond donné. Fixez la règle d’arrondi dans le compte rendu. Testez les deux situations où le plafond s’applique ou reste sans effet, puis utilisez la stratégie sur une commande existante.

## 8. Livrables attendus

Déposez un dépôt Git ou une archive ZIP avec :

- les fichiers fournis et les ajouts `MainEtudiant.java` et `LivraisonPointRelais.java` dans le paquetage `strategy` ;
- les tests JUnit 5 et les indications nécessaires pour les exécuter ;
- le diagramme UML dans un format lisible, par exemple Mermaid, PNG ou PDF ;
- un court compte rendu comprenant le tableau des calculs, les observations sur les changements de stratégie et l’analyse demandée.

## 9. Barème sur 20

| Critère | Points |
|---|---:|
| Exécution de la démonstration et vérification des cinq calculs | 3 |
| Lecture des contrats, identification des rôles et compréhension de l’ordre des opérations | 3 |
| Démonstration du changement de stratégie sur une même commande | 3 |
| Nouvelle stratégie de livraison et respect du contrat existant | 3 |
| Diagramme UML fidèle aux sources et à l’extension | 3 |
| Tests JUnit 5, dont les seuils et les tests d’intégration | 4 |
| Analyse critique et clarté des livrables | 1 |
| **Total** | **20** |

Le bonus peut rapporter jusqu’à 2 points, avec une note finale plafonnée à 20/20.
