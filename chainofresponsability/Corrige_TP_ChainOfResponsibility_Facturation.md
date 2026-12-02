# Corrigé détaillé - TP « Le patron de conception Chain of Responsibility appliqué à un système de facturation »

> BUT Informatique - 2ᵉ année · Corrigé du TP décrit dans `TP_ChainOfResponsibility_Facturation.docx`.
> Le code ci-dessous a été compilé et exécuté (JDK, `javac`/`java`) pour vérifier qu'il fonctionne réellement ; la trace d'exécution obtenue est reproduite telle quelle en section 6.

## Sommaire

1. [Rappel du besoin](#1-rappel-du-besoin)
2. [Diagrammes UML et diagramme de séquence](#2-diagrammes-uml-et-diagramme-de-séquence)
3. [Choix de conception justifiés](#3-choix-de-conception-justifiés)
4. [Arborescence du projet](#4-arborescence-du-projet)
5. [Code source complet et commenté](#5-code-source-complet-et-commenté)
6. [Trace d'exécution réelle](#6-trace-dexécution-réelle)
7. [Grille d'auto-évaluation (mapping avec le barème)](#7-grille-dauto-évaluation-mapping-avec-le-barème)
8. [Bonus (section 4.6 de l'énoncé)](#8-bonus-section-46-de-lénoncé)

---

## 1. Rappel du besoin

TechDistrib valide ses factures fournisseurs selon un plafond de montant : un agent comptable jusqu'à 500 €, un responsable comptable jusqu'à 5 000 €, un directeur financier jusqu'à 20 000 €, et la direction générale au-delà. Le TP demande de remplacer la cascade de `if`/`else if` codée en dur par une chaîne de responsabilité : chaque niveau hiérarchique est un objet indépendant qui décide seul de traiter la demande ou de la transmettre au niveau suivant, sans que le code appelant ait besoin de connaître la structure de la chaîne.

## 2. Diagrammes UML et diagramme de séquence

### 2.1 Diagramme de classes

```
 «abstract»
 ApprobateurFacture
 ───────────────────────────────────────────
 - successeur: ApprobateurFacture
 + setSuccesseur(ApprobateurFacture): void
 + traiter(DemandeApprobation): ResultatApprobation   {final}
 # peutApprouver(DemandeApprobation): boolean          {abstract}
 # approuver(DemandeApprobation): ResultatApprobation  {abstract}
              △
              │
   ┌──────────┼──────────────┬────────────────────┐
   │                          │                    │
 «abstract»                DirectionGenerale   ControleFournisseur (bonus)
 NiveauApprobation          ──────────────────  ────────────────────────
 ───────────────────        approuve toujours   bloque un fournisseur
 - nomNiveau: String                             sur liste noire,
 - plafond: double                                indépendamment du montant
   △        △        △
   │        │        │
 AgentComptable  ResponsableComptable  DirecteurFinancier
 (plafond 500€)  (plafond 5 000€)      (plafond 20 000€)


 DemandeApprobation                       ResultatApprobation
 ───────────────────                      ─────────────────────
 -reference: String                       -approuve: boolean
 -fournisseur: String                     -approbateur: String
 -montant: double                         -message: String
 -description: String
```

### 2.2 Diagramme de séquence : propagation d'une demande de 8 000 €

```
Main            AgentComptable       ResponsableComptable    DirecteurFinancier
 │  traiter(8000€)   │                        │                       │
 │──────────────────▶│                        │                       │
 │                    │ peutApprouver? 8000>500 → non                 │
 │                    │───────────────────────▶│                       │
 │                    │   (successeur.traiter)  │ peutApprouver? 8000>5000 → non
 │                    │                        │──────────────────────▶│
 │                    │                        │   (successeur.traiter) │ peutApprouver? 8000≤20000 → oui
 │                    │                        │                       │ approuver(demande)
 │                    │                        │                       │───┐
 │                    │                        │                       │◀──┘ ResultatApprobation(approuvé)
 │◀───────────────────────────────────────────────────────────────────│
 │  ResultatApprobation("Directeur financier")                         │
```

## 3. Choix de conception justifiés

**`traiter(...)` est déclarée `final`.** C'est la méthode modèle (template method) qui garantit que tous les maillons appliquent exactement la même logique de propagation (vérifier, sinon transmettre). Si elle n'était pas `final`, une sous-classe pourrait redéfinir la propagation elle-même et rompre la cohérence de la chaîne, la variation autorisée est cantonnée aux deux méthodes abstraites `peutApprouver(...)` et `approuver(...)`.

**Classe intermédiaire `NiveauApprobation`.** Les trois premiers niveaux (agent, responsable, directeur) ne diffèrent que par leur nom et leur plafond ; cette logique commune est factorisée dans une classe abstraite `NiveauApprobation` dont ils héritent, chacun ne fournissant que ces deux valeurs à son constructeur. `DirectionGenerale` n'en hérite volontairement pas : elle n'a pas de plafond au sens propre (elle approuve toujours), son rôle est sémantiquement différent : un filet de sécurité, pas un palier d'où un héritage direct de `ApprobateurFacture`.

**Traçabilité intégrée dans `traiter(...)`.** Chaque passage dans un maillon est journalisé sur la sortie standard avant toute décision. Cela répond au bonus « traçabilité » (section 4.6) sans imposer aux sous-classes de s'en préoccuper : la journalisation vit dans la méthode modèle, donc s'applique uniformément à tous les maillons présents et futurs.

**`DirectionGenerale` garantit qu'aucune demande n'est perdue.** Comme elle approuve systématiquement (`peutApprouver` renvoie toujours `true`), la chaîne ne peut jamais atteindre son dernier maillon sans obtenir de réponse, même si un développeur oublie de la placer en bout de chaîne, chaque maillon gère explicitement le cas `successeur == null` dans `ApprobateurFacture.traiter(...)`.

**Le client ne connaît que le premier maillon.** `Main` appelle `premierMaillon.traiter(demande)` de façon strictement identique quel que soit le montant : c'est la structure de la chaîne, assemblée une seule fois via `setSuccesseur(...)`, qui détermine quel niveau traitera effectivement chaque demande.

## 4. Arborescence du projet

```
src/
└── fr/techdistrib/facturation/
    ├── approbation/
    │   ├── modele/
    │   │   ├── DemandeApprobation.java
    │   │   └── ResultatApprobation.java
    │   ├── ApprobateurFacture.java        (gestionnaire abstrait)
    │   ├── ConstructeurChaine.java        (bonus, section 8.2)
    │   └── niveaux/
    │       ├── NiveauApprobation.java     (classe intermédiaire, factorise le plafond)
    │       ├── AgentComptable.java
    │       ├── ResponsableComptable.java
    │       ├── DirecteurFinancier.java
    │       ├── DirectionGenerale.java
    │       └── ControleFournisseur.java   (bonus, section 8.1)
    └── Main.java
```

## 5. Code source complet et commenté

### 5.1 Paquetage `approbation.modele`

#### `DemandeApprobation.java`

```java
package fr.techdistrib.facturation.approbation.modele;

/**
 * Demande d'approbation d'une facture fournisseur, soumise au premier
 * maillon de la chaîne de responsabilité.
 */
public class DemandeApprobation {

    private final String reference;
    private final String fournisseur;
    private final double montant;
    private final String description;

    public DemandeApprobation(String reference, String fournisseur, double montant, String description) {
        this.reference = reference;
        this.fournisseur = fournisseur;
        this.montant = montant;
        this.description = description;
    }

    public String getReference() {
        return reference;
    }

    public String getFournisseur() {
        return fournisseur;
    }

    public double getMontant() {
        return montant;
    }

    public String getDescription() {
        return description;
    }
}
```

#### `ResultatApprobation.java`

```java
package fr.techdistrib.facturation.approbation.modele;

/**
 * Décision finale rendue par la chaîne pour une DemandeApprobation donnée.
 */
public class ResultatApprobation {

    private final boolean approuve;
    private final String approbateur;
    private final String message;

    public ResultatApprobation(boolean approuve, String approbateur, String message) {
        this.approuve = approuve;
        this.approbateur = approbateur;
        this.message = message;
    }

    public boolean isApprouve() {
        return approuve;
    }

    public String getApprobateur() {
        return approbateur;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (approuve ? "APPROUVEE" : "REFUSEE") + " - approbateur=" + approbateur + " - " + message;
    }
}
```

### 5.2 Le gestionnaire abstrait cœur du TP

#### `ApprobateurFacture.java`

```java
package fr.techdistrib.facturation.approbation;

import fr.techdistrib.facturation.approbation.modele.DemandeApprobation;
import fr.techdistrib.facturation.approbation.modele.ResultatApprobation;

/**
 * Gestionnaire abstrait de la chaîne de responsabilité.
 *
 * traiter(...) est la méthode modèle (template method) : elle est déclarée
 * final pour garantir que TOUS les maillons appliquent la même logique de
 * propagation (je traite, ou je transmets à mon successeur). Seules les
 * règles métier peutApprouver(...) et approuver(...) varient d'un maillon à
 * l'autre, c'est ce que chaque sous-classe doit définir.
 *
 * Remarque de nommage (utile pour le bonus 4.6, section ControleFournisseur
 * du corrigé) : "approuver" désigne ici « ce maillon rend la décision finale »,
 * pas nécessairement une décision positive, un maillon peut très bien
 * répondre par un ResultatApprobation refusé dans sa méthode approuver(...).
 */
public abstract class ApprobateurFacture {

    private ApprobateurFacture successeur;

    public void setSuccesseur(ApprobateurFacture successeur) {
        this.successeur = successeur;
    }

    public final ResultatApprobation traiter(DemandeApprobation demande) {
        // Traçabilité (bonus 4.6) : journalise chaque maillon traversé.
        System.out.println("[Chaîne] " + getClass().getSimpleName() + " examine la demande "
                + demande.getReference() + " (" + String.format("%.2f", demande.getMontant()) + " EUR)");

        if (peutApprouver(demande)) {
            return approuver(demande);
        }
        if (successeur != null) {
            return successeur.traiter(demande);
        }
        return new ResultatApprobation(false, null,
                "Aucun approbateur disponible pour cette demande.");
    }

    protected abstract boolean peutApprouver(DemandeApprobation demande);

    protected abstract ResultatApprobation approuver(DemandeApprobation demande);
}
```

### 5.3 Paquetage `approbation.niveaux`

#### `NiveauApprobation.java` (classe intermédiaire)

```java
package fr.techdistrib.facturation.approbation.niveaux;

import fr.techdistrib.facturation.approbation.ApprobateurFacture;
import fr.techdistrib.facturation.approbation.modele.DemandeApprobation;
import fr.techdistrib.facturation.approbation.modele.ResultatApprobation;

/**
 * Factorise la logique commune aux trois premiers niveaux d'approbation :
 * chacun n'est caractérisé que par son nom et son plafond. DirectionGenerale
 * n'hérite volontairement PAS de cette classe : elle n'a pas de plafond, son
 * rôle est différent (dernier filet de sécurité, voir DirectionGenerale.java).
 */
public abstract class NiveauApprobation extends ApprobateurFacture {

    private final String nomNiveau;
    private final double plafond;

    protected NiveauApprobation(String nomNiveau, double plafond) {
        this.nomNiveau = nomNiveau;
        this.plafond = plafond;
    }

    @Override
    protected boolean peutApprouver(DemandeApprobation demande) {
        return demande.getMontant() <= plafond;
    }

    @Override
    protected ResultatApprobation approuver(DemandeApprobation demande) {
        return new ResultatApprobation(true, nomNiveau,
                "Facture approuvée par " + nomNiveau + " (plafond " + String.format("%.2f", plafond) + " EUR).");
    }
}
```

#### `AgentComptable.java`, `ResponsableComptable.java`, `DirecteurFinancier.java`

```java
package fr.techdistrib.facturation.approbation.niveaux;

public class AgentComptable extends NiveauApprobation {
    public AgentComptable() {
        super("Agent comptable", 500.0);
    }
}
```

```java
package fr.techdistrib.facturation.approbation.niveaux;

public class ResponsableComptable extends NiveauApprobation {
    public ResponsableComptable() {
        super("Responsable comptable", 5000.0);
    }
}
```

```java
package fr.techdistrib.facturation.approbation.niveaux;

public class DirecteurFinancier extends NiveauApprobation {
    public DirecteurFinancier() {
        super("Directeur financier", 20000.0);
    }
}
```

#### `DirectionGenerale.java`

```java
package fr.techdistrib.facturation.approbation.niveaux;

import fr.techdistrib.facturation.approbation.ApprobateurFacture;
import fr.techdistrib.facturation.approbation.modele.DemandeApprobation;
import fr.techdistrib.facturation.approbation.modele.ResultatApprobation;

/**
 * Dernier maillon de la chaîne : n'a pas de plafond, approuve toujours.
 * C'est le filet de sécurité qui garantit qu'aucune demande n'atteint la fin
 * de la chaîne sans réponse, quelle que soit sa longueur ou son ordre.
 */
public class DirectionGenerale extends ApprobateurFacture {

    @Override
    protected boolean peutApprouver(DemandeApprobation demande) {
        return true;
    }

    @Override
    protected ResultatApprobation approuver(DemandeApprobation demande) {
        return new ResultatApprobation(true, "Direction générale",
                "Facture approuvée par la Direction générale (aucun plafond).");
    }
}
```

### 5.4 Classe cliente `Main.java`

```java
package fr.techdistrib.facturation;

import fr.techdistrib.facturation.approbation.ApprobateurFacture;
import fr.techdistrib.facturation.approbation.modele.DemandeApprobation;
import fr.techdistrib.facturation.approbation.modele.ResultatApprobation;
import fr.techdistrib.facturation.approbation.niveaux.AgentComptable;
import fr.techdistrib.facturation.approbation.niveaux.DirecteurFinancier;
import fr.techdistrib.facturation.approbation.niveaux.DirectionGenerale;
import fr.techdistrib.facturation.approbation.niveaux.ResponsableComptable;

/**
 * Classe cliente de démonstration (section 4.5 de l'énoncé).
 *
 * Point essentiel : le code qui soumet une demande (premierMaillon.traiter(demande))
 * ne change JAMAIS selon le montant. C'est la chaîne, construite une seule
 * fois, qui détermine quel niveau finit par traiter chaque demande.
 */
public class Main {

    public static void main(String[] args) {

        // 1. Construction de la chaîne : agent → responsable → directeur → direction générale
        ApprobateurFacture agent = new AgentComptable();
        ApprobateurFacture responsable = new ResponsableComptable();
        ApprobateurFacture directeur = new DirecteurFinancier();
        ApprobateurFacture direction = new DirectionGenerale();

        agent.setSuccesseur(responsable);
        responsable.setSuccesseur(directeur);
        directeur.setSuccesseur(direction);

        ApprobateurFacture premierMaillon = agent;

        // 2. Soumission de plusieurs demandes de montants différents
        DemandeApprobation demande1 = new DemandeApprobation("F-1001", "Papeterie Duval", 300.00, "Fournitures de bureau");
        DemandeApprobation demande2 = new DemandeApprobation("F-1002", "Matériel Pro SARL", 3000.00, "Câblage réseau");
        DemandeApprobation demande3 = new DemandeApprobation("F-1003", "GrossisteInfo", 15000.00, "Lot de 20 ordinateurs portables");
        DemandeApprobation demande4 = new DemandeApprobation("F-1004", "BâtiTech Construction", 50000.00, "Aménagement du nouvel entrepôt");

        for (DemandeApprobation demande : new DemandeApprobation[]{demande1, demande2, demande3, demande4}) {
            System.out.println("\n>>> Demande " + demande.getReference() + " : "
                    + String.format("%.2f", demande.getMontant()) + " EUR (" + demande.getFournisseur() + ")");
            ResultatApprobation resultat = premierMaillon.traiter(demande);
            System.out.println("Résultat : " + resultat);
        }
    }
}
```

## 6. Trace d'exécution réelle

Compilation : `javac -encoding UTF-8 -d out $(find src -name "*.java")` : aucune erreur, aucun avertissement.

Exécution : `java -cp out fr.techdistrib.facturation.Main` : sortie obtenue (copiée telle quelle) :

```
>>> Demande F-1001 : 300.00 EUR (Papeterie Duval)
[Chaîne] AgentComptable examine la demande F-1001 (300.00 EUR)
Résultat : APPROUVEE - approbateur=Agent comptable - Facture approuvée par Agent comptable (plafond 500.00 EUR).

>>> Demande F-1002 : 3000.00 EUR (Matériel Pro SARL)
[Chaîne] AgentComptable examine la demande F-1002 (3000.00 EUR)
[Chaîne] ResponsableComptable examine la demande F-1002 (3000.00 EUR)
Résultat : APPROUVEE - approbateur=Responsable comptable - Facture approuvée par Responsable comptable (plafond 5000.00 EUR).

>>> Demande F-1003 : 15000.00 EUR (GrossisteInfo)
[Chaîne] AgentComptable examine la demande F-1003 (15000.00 EUR)
[Chaîne] ResponsableComptable examine la demande F-1003 (15000.00 EUR)
[Chaîne] DirecteurFinancier examine la demande F-1003 (15000.00 EUR)
Résultat : APPROUVEE - approbateur=Directeur financier - Facture approuvée par Directeur financier (plafond 20000.00 EUR).

>>> Demande F-1004 : 50000.00 EUR (BâtiTech Construction)
[Chaîne] AgentComptable examine la demande F-1004 (50000.00 EUR)
[Chaîne] ResponsableComptable examine la demande F-1004 (50000.00 EUR)
[Chaîne] DirecteurFinancier examine la demande F-1004 (50000.00 EUR)
[Chaîne] DirectionGenerale examine la demande F-1004 (50000.00 EUR)
Résultat : APPROUVEE - approbateur=Direction générale - Facture approuvée par la Direction générale (aucun plafond).
```

**Vérification** : la demande F-1003 (15 000 €) traverse bien AgentComptable (plafond 500 €, refuse) puis ResponsableComptable (plafond 5 000 €, refuse) avant d'être approuvée par DirecteurFinancier (plafond 20 000 €, 15 000 ≤ 20 000). La demande F-1004 (50 000 €), supérieure à tous les plafonds fixes, traverse la chaîne entière jusqu'à DirectionGenerale, qui l'approuve puisqu'elle n'a pas de plafond. Le nombre de lignes `[Chaîne] ... examine la demande` correspond exactement, pour chaque facture, au nombre de niveaux qui ont dû être consultés avant d'obtenir une réponse, c'est la preuve visible du fonctionnement de la chaîne.

## 7. Grille d'auto-évaluation (mapping avec le barème)

| Critère du barème | Points | Où le voir dans cette solution |
|---|---|---|
| Diagramme UML (chaîne) + diagramme de séquence | 3 | Section 2 |
| Classe abstraite ApprobateurFacture : chaînage et méthode modèle | 5 | Section 5.2 : `successeur`, `traiter(...)` final, deux méthodes abstraites |
| Implémentation correcte des 4 niveaux et de leurs plafonds | 5 | Section 5.3 : `NiveauApprobation` + les trois niveaux à plafond, `DirectionGenerale` |
| Construction de la chaîne et classe cliente démontrant plusieurs montants | 4 | Section 5.4 : quatre demandes couvrant chacun des quatre niveaux |
| Robustesse (fin de chaîne toujours prise en charge) | 1 | `DirectionGenerale.peutApprouver` renvoie toujours `true` ; `ApprobateurFacture.traiter` gère aussi le cas `successeur == null` |
| Rapport d'analyse critique | 2 | À rédiger par l'étudiant à partir des justifications de la section 3 et de la comparaison des patrons (section 8.3) |

## 8. Bonus (section 4.6 de l'énoncé)

### 8.1 Maillon indépendant du montant : `ControleFournisseur`

Placé en tête de chaîne, ce maillon bloque toute demande dont le fournisseur figure sur une liste noire, quel que soit le montant, la preuve que le critère de passage d'un maillon à l'autre n'est pas nécessairement une comparaison de montant.

```java
package fr.techdistrib.facturation.approbation.niveaux;

import fr.techdistrib.facturation.approbation.ApprobateurFacture;
import fr.techdistrib.facturation.approbation.modele.DemandeApprobation;
import fr.techdistrib.facturation.approbation.modele.ResultatApprobation;

import java.util.Set;

public class ControleFournisseur extends ApprobateurFacture {

    private final Set<String> fournisseursBlacklistes;

    public ControleFournisseur(Set<String> fournisseursBlacklistes) {
        this.fournisseursBlacklistes = fournisseursBlacklistes;
    }

    @Override
    protected boolean peutApprouver(DemandeApprobation demande) {
        return fournisseursBlacklistes.contains(demande.getFournisseur());
    }

    @Override
    protected ResultatApprobation approuver(DemandeApprobation demande) {
        return new ResultatApprobation(false, "Contrôle fournisseur",
                "Fournisseur " + demande.getFournisseur() + " bloqué : aucune facture ne peut être validée.");
    }
}
```

### 8.2 Construction dynamique de la chaîne : `ConstructeurChaine`

```java
package fr.techdistrib.facturation.approbation;

import java.util.List;

public final class ConstructeurChaine {

    private ConstructeurChaine() {
    }

    public static ApprobateurFacture construire(List<ApprobateurFacture> maillons) {
        if (maillons == null || maillons.isEmpty()) {
            throw new IllegalArgumentException("La liste de maillons ne peut pas être vide.");
        }
        for (int i = 0; i < maillons.size() - 1; i++) {
            maillons.get(i).setSuccesseur(maillons.get(i + 1));
        }
        return maillons.get(0);
    }
}
```

**Vérification (compilée et exécutée séparément)**, en combinant les deux bonus, chaîne construite dynamiquement à partir d'une `List<ApprobateurFacture>` commençant par `ControleFournisseur` :

```
--- Fournisseur bloqué, montant pourtant modeste ---
[Chaîne] ControleFournisseur examine la demande F-2001 (100.00 EUR)
REFUSEE - approbateur=Contrôle fournisseur - Fournisseur Fournisseur Douteux SARL bloqué : aucune facture ne peut être validée.

--- Fournisseur normal, montant modeste ---
[Chaîne] ControleFournisseur examine la demande F-2002 (100.00 EUR)
[Chaîne] AgentComptable examine la demande F-2002 (100.00 EUR)
APPROUVEE - approbateur=Agent comptable - Facture approuvée par Agent comptable (plafond 500.00 EUR).
```

Le fournisseur bloqué est rejeté dès le premier maillon, avant même d'avoir été comparé à un plafond de montant ; le fournisseur normal traverse `ControleFournisseur` sans y être arrêté puis est traité normalement par `AgentComptable`. La chaîne a été assemblée par `ConstructeurChaine.construire(...)` à partir d'une simple liste, sans un seul appel explicite à `setSuccesseur(...)` dans le code client.

### 8.3 Chain of Responsibility, Facade et Adapter : quand utiliser lequel ?

Les trois patrons vus dans les TP successifs répondent chacun à un problème structurellement différent, malgré une intuition commune (interposer un ou plusieurs objets entre un client et ce qu'il veut accomplir) :

- **Facade** convient quand l'enchaînement d'étapes est **fixe et connu à l'avance** : le TP « émission de facture client » orchestre toujours les six mêmes services, dans le même ordre. La façade centralise cette orchestration derrière un point d'entrée unique.
- **Adapter** convient quand il faut **intégrer un composant existant à l'interface incompatible**, sans pouvoir le modifier : le TP « passerelle de paiement partenaire » adapte une bibliothèque tierce dont la signature ne correspond pas à celle attendue par l'application.
- **Chain of Responsibility** convient quand le **nombre et l'ordre des étapes ne sont pas fixés dans le code client**, et que chaque étape peut interrompre le flux ou le laisser continuer : ici, le nombre de niveaux hiérarchiques pourrait changer (ajout d'un niveau intermédiaire, retrait de la direction générale dans une petite structure) sans que `Main` ait besoin d'être modifié, seule la construction de la chaîne change.

Une manière simple de trancher en entretien ou en revue de code : si la question est « comment cacher la complexité d'un sous-système que je maîtrise entièrement ? », penser Facade ; si c'est « comment faire parler deux interfaces qui ne se comprennent pas ? », penser Adapter ; si c'est « comment faire décider un nombre variable d'objets, chacun pouvant arrêter le traitement ? », penser Chain of Responsibility.

### 8.4 Exemple de tests unitaires JUnit 5

Squelette de tests à adapter (nécessite la dépendance `org.junit.jupiter:junit-jupiter` sur le classpath, non installée dans cet environnement, code fourni à titre d'exemple de structure, non exécuté ici) :

```java
package fr.techdistrib.facturation.approbation;

import fr.techdistrib.facturation.approbation.modele.DemandeApprobation;
import fr.techdistrib.facturation.approbation.modele.ResultatApprobation;
import fr.techdistrib.facturation.approbation.niveaux.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApprobateurFactureTest {

    private ApprobateurFacture chaine;

    @BeforeEach
    void setUp() {
        ApprobateurFacture agent = new AgentComptable();
        ApprobateurFacture responsable = new ResponsableComptable();
        ApprobateurFacture directeur = new DirecteurFinancier();
        ApprobateurFacture direction = new DirectionGenerale();
        agent.setSuccesseur(responsable);
        responsable.setSuccesseur(directeur);
        directeur.setSuccesseur(direction);
        chaine = agent;
    }

    @Test
    void montantFaible_traiteParAgentComptable() {
        DemandeApprobation demande = new DemandeApprobation("T1", "Fournisseur A", 200.0, "Test");
        ResultatApprobation resultat = chaine.traiter(demande);

        assertTrue(resultat.isApprouve());
        assertEquals("Agent comptable", resultat.getApprobateur());
    }

    @Test
    void montantIntermediaire_traiteParResponsableComptable() {
        DemandeApprobation demande = new DemandeApprobation("T2", "Fournisseur B", 3000.0, "Test");
        ResultatApprobation resultat = chaine.traiter(demande);

        assertEquals("Responsable comptable", resultat.getApprobateur());
    }

    @Test
    void montantEleve_traiteParDirectionGenerale() {
        DemandeApprobation demande = new DemandeApprobation("T3", "Fournisseur C", 100000.0, "Test");
        ResultatApprobation resultat = chaine.traiter(demande);

        assertTrue(resultat.isApprouve());
        assertEquals("Direction générale", resultat.getApprobateur());
    }

    @Test
    void montantALaLimite_estApprouveParLeNiveauCorrespondant() {
        // 500.00 est encore de la responsabilité de AgentComptable (plafond inclusif)
        DemandeApprobation demande = new DemandeApprobation("T4", "Fournisseur D", 500.0, "Test");
        ResultatApprobation resultat = chaine.traiter(demande);

        assertEquals("Agent comptable", resultat.getApprobateur());
    }
}
```
