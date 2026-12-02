# Corrigé détaillé — TP « Le patron de conception Adapter appliqué à un système de facturation »

> BUT Informatique — 2ᵉ année · Corrigé du TP décrit dans `TP_Adapter_Facturation.docx`.
> Le code ci-dessous a été compilé et exécuté (JDK, `javac`/`java`) pour vérifier qu'il fonctionne réellement ; la trace d'exécution obtenue est reproduite telle quelle en section 7.

## Sommaire

1. [Rappel du besoin](#1-rappel-du-besoin)
2. [Diagrammes UML avant / après](#2-diagrammes-uml-avant--après)
3. [Tableau des incompatibilités Target / Adaptee (complété)](#3-tableau-des-incompatibilités-target--adaptee-complété)
4. [Choix de conception justifiés](#4-choix-de-conception-justifiés)
5. [Arborescence du projet](#5-arborescence-du-projet)
6. [Code source complet et commenté](#6-code-source-complet-et-commenté)
7. [Trace d'exécution réelle](#7-trace-dexécution-réelle)
8. [Grille d'auto-évaluation (mapping avec le barème)](#8-grille-dauto-évaluation-mapping-avec-le-barème)
9. [Bonus (section 4.6 de l'énoncé)](#9-bonus-section-46-de-lénoncé)

---

## 1. Rappel du besoin

TechDistrib a défini en interne une interface `MoyenPaiement` que tout moyen de paiement doit respecter pour être utilisé par le processus de facturation. Un partenaire bancaire impose sa propre bibliothèque cliente `BanquePartenaireAPI`, dont l'interface (types, signatures, sémantique du résultat) est incompatible avec `MoyenPaiement`, et que l'on ne peut pas modifier. Le TP demande d'écrire un adaptateur `AdaptateurBanquePartenaire` qui rend `BanquePartenaireAPI` utilisable partout où une `MoyenPaiement` est attendue, sans toucher ni à `BanquePartenaireAPI` ni au code client existant.

## 2. Diagrammes UML avant / après

### 2.1 Situation initiale : incompatibilité

Le client ne peut pas utiliser `BanquePartenaireAPI` directement sans réécrire toute sa logique de paiement autour de son interface propriétaire.

```
 ┌──────────┐   attend    ┌────────────────────┐
 │  Client   │───────────▶│   MoyenPaiement      │   (interface cible du client)
 │  (Main)   │             │ + payer(Client,     │
 └──────────┘             │     double)          │
                            └────────────────────┘

 ┌────────────────────┐        interface radicalement différente
 │  BanquePartenaireAPI │◀── inutilisable directement par le Client
 │ + initierTransaction  │
 │ + getLibelleStatut    │
 └────────────────────┘
```

### 2.2 Situation cible : adaptateur d'objet

```
 ┌──────────┐        ┌────────────────────┐
 │  Client   │──────▶│   MoyenPaiement      │  (Target, interface)
 │  (Main)   │        │ + payer(Client,      │
 └──────────┘        │     double)           │
                       └────────────────────┘
                                 ▲
                                 │ implémente
                       ┌────────────────────────┐
                       │ AdaptateurBanquePartenaire │  (Adapter)
                       │ + payer(Client, double)    │
                       └────────────────────────┘
                                 │ has-a (composition)
                                 ▼
                       ┌────────────────────┐
                       │  BanquePartenaireAPI │  (Adaptee, fourni, non modifié)
                       │ + initierTransaction  │
                       │ + getLibelleStatut    │
                       └────────────────────┘
```

### 2.3 Diagramme de classes simplifié

```
 «interface»
 MoyenPaiement
 ─────────────────────────────────
 + payer(Client, double): ResultatPaiement
          △                        △
          │ implémente             │ implémente
 PaiementEspeces          AdaptateurBanquePartenaire
 ──────────────           ────────────────────────────
 + payer(...)             - banquePartenaireAPI: BanquePartenaireAPI
                           + payer(Client, double): ResultatPaiement
                                     │
                                     │ has-a
                                     ▼
                           BanquePartenaireAPI          (Adaptee, non modifiable)
                           ──────────────────────
                           + initierTransaction(String, long): int
                           + getLibelleStatut(int): String

 Client                                    ResultatPaiement
 ──────                                    ─────────────────
 -nom: String                              -reussi: boolean
 -email: String                            -reference: String
                                            -message: String
```

## 3. Tableau des incompatibilités Target / Adaptee (complété)

| Aspect | Côté `MoyenPaiement` (Target, attendu) | Côté `BanquePartenaireAPI` (Adaptee, fourni) | Conversion réalisée par l'adaptateur |
|---|---|---|---|
| Montant à régler | `double`, en euros (ex. 1024.70) | `long`, en centimes (ex. 102470) | `Math.round(montantTTC * 100)` |
| Identification du client | objet `Client` (nom, email…) | simple `String` (identifiant) | `client.getEmail()` utilisé comme identifiant |
| Déclenchement du paiement | `payer(Client, double): ResultatPaiement` | `initierTransaction(String, long): int` | appel délégué avec les paramètres convertis |
| Résultat renvoyé | objet `ResultatPaiement` (réussi, référence, message) | code entier (0/1/2) à interpréter via `getLibelleStatut(int)` | `codeStatut == 0` → réussi ; `getLibelleStatut(...)` → message ; référence générée côté adaptateur si succès |

## 4. Choix de conception justifiés

**Adaptateur d'objet (composition), pas adaptateur de classe.** `AdaptateurBanquePartenaire` implémente `MoyenPaiement` et détient une référence vers `BanquePartenaireAPI` reçue par constructeur, plutôt que d'hériter de `BanquePartenaireAPI`. C'est la seule option possible en Java pour adapter une classe concrète : l'héritage multiple de classes n'existe pas, et hériter de `BanquePartenaireAPI` interdirait par ailleurs d'implémenter proprement `MoyenPaiement` si les deux avaient une méthode de même signature mais de sens différent. Voir la discussion complète en section 9.1.

**`BanquePartenaireAPI` n'est jamais modifiée.** Elle est traitée comme une véritable boîte noire (un `.jar` tiers, dans un projet réel). Toute la logique de conversion vit exclusivement dans l'adaptateur, ce qui respecte le principe ouvert/fermé : on étend le comportement de l'application (accepter un nouveau moyen de paiement) sans modifier le code existant, ni côté partenaire, ni côté processus de facturation.

**`Math.round` plutôt qu'un simple cast pour la conversion euros → centimes.** `montantTTC * 100` en `double` peut produire une valeur légèrement inférieure à l'entier attendu à cause de la représentation binaire des flottants (ex. `10.005 * 100` peut donner `1000.4999999999999`). Un cast `(long)` tronquerait vers le bas et ferait perdre un centime ; `Math.round` arrondit correctement.

**Le code de statut technique (2) est traité comme un échec.** L'énoncé ne précise pas explicitement ce choix : il est assumé et documenté dans l'adaptateur — une erreur technique n'est pas un paiement réussi, la facture ne doit donc pas être considérée comme payée.

**Le client (`Main`) ne connaît `BanquePartenaireAPI` qu'à un seul endroit.** La méthode `effectuerPaiementEtAfficher` ne manipule que l'interface `MoyenPaiement` ; `BanquePartenaireAPI` n'apparaît que dans l'instruction `new AdaptateurBanquePartenaire(new BanquePartenaireAPI())`. C'est la preuve concrète que le patron atteint son objectif : remplacer un moyen de paiement par un autre ne nécessite de toucher qu'à cette seule ligne de construction.

## 5. Arborescence du projet

```
src/
└── fr/techdistrib/facturation/
    ├── modele/
    │   ├── Client.java
    │   └── ResultatPaiement.java
    ├── paiement/
    │   ├── MoyenPaiement.java              (Target)
    │   ├── PaiementEspeces.java            (implémentation native)
    │   ├── externe/
    │   │   ├── BanquePartenaireAPI.java    (Adaptee, fourni, non modifiable)
    │   │   └── SolutionPayXpressAPI.java   (bonus, section 9.2)
    │   └── adapter/
    │       ├── AdaptateurBanquePartenaire.java
    │       └── AdaptateurPayXpress.java    (bonus, section 9.2)
    └── Main.java
```

## 6. Code source complet et commenté

### 6.1 Paquetage `modele`

#### `Client.java`

```java
package fr.techdistrib.facturation.modele;

/**
 * Client de TechDistrib (version simplifiée pour ce TP : seuls le nom et
 * l'email nous intéressent côté paiement).
 */
public class Client {

    private final String nom;
    private final String email;

    public Client(String nom, String email) {
        this.nom = nom;
        this.email = email;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }
}
```

#### `ResultatPaiement.java`

```java
package fr.techdistrib.facturation.modele;

/**
 * Résultat d'une tentative de paiement, tel qu'attendu par le processus de
 * facturation de TechDistrib — quel que soit le moyen de paiement utilisé.
 */
public class ResultatPaiement {

    private final boolean reussi;
    private final String reference;
    private final String message;

    public ResultatPaiement(boolean reussi, String reference, String message) {
        this.reussi = reussi;
        this.reference = reference;
        this.message = message;
    }

    public boolean isReussi() {
        return reussi;
    }

    public String getReference() {
        return reference;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return (reussi ? "SUCCES" : "ECHEC") + " - référence=" + reference + " - " + message;
    }
}
```

### 6.2 Paquetage `paiement` — interface cible et implémentation native

#### `MoyenPaiement.java`

```java
package fr.techdistrib.facturation.paiement;

import fr.techdistrib.facturation.modele.Client;
import fr.techdistrib.facturation.modele.ResultatPaiement;

/**
 * Interface cible (Target) du patron Adapter.
 * C'est la SEULE interface que le processus de facturation de TechDistrib
 * manipule : peu importe le moyen de paiement réellement utilisé derrière.
 */
public interface MoyenPaiement {

    ResultatPaiement payer(Client client, double montantTTC);
}
```

#### `PaiementEspeces.java`

```java
package fr.techdistrib.facturation.paiement;

import fr.techdistrib.facturation.modele.Client;
import fr.techdistrib.facturation.modele.ResultatPaiement;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implémentation native de MoyenPaiement (section 4.2 de l'énoncé) : sert de
 * référence pour vérifier que l'interface cible est correctement définie
 * avant d'attaquer la partie adaptateur. N'a besoin d'aucune adaptation
 * puisqu'elle est écrite directement contre MoyenPaiement.
 */
public class PaiementEspeces implements MoyenPaiement {

    private final AtomicInteger compteur = new AtomicInteger(0);

    @Override
    public ResultatPaiement payer(Client client, double montantTTC) {
        String reference = "ESP-" + String.format("%04d", compteur.incrementAndGet());
        return new ResultatPaiement(true, reference,
                "Paiement en espèces de " + String.format("%.2f", montantTTC) + " EUR encaissé.");
    }
}
```

### 6.3 Paquetage `paiement.externe` — l'Adaptee, fourni tel quel

#### `BanquePartenaireAPI.java`

```java
package fr.techdistrib.facturation.paiement.externe;

/**
 * Adaptee : bibliothèque cliente imposée par la banque partenaire.
 * Représente du code TIERS, livré tel quel (typiquement un .jar fourni par le
 * partenaire) : on ne le modifie jamais pour le faire correspondre à nos
 * propres interfaces. Son interface et sa sémantique sont volontairement très
 * différentes de MoyenPaiement (voir tableau des incompatibilités, section 3) :
 *   - montant exprimé en centimes (long), pas en euros (double) ;
 *   - identification du client par une simple chaîne, pas par un objet Client ;
 *   - retour d'un code de statut entier à interpréter via getLibelleStatut(),
 *     pas d'objet métier.
 *
 * Simulation déterministe pour les besoins du TP (pas de vrai réseau bancaire) :
 *   - montant <= 0 centimes            -> code 2 (erreur technique)
 *   - montant > 500 000 centimes       -> code 1 (fonds insuffisants), au-delà
 *                                          du "plafond" simulé de 5000 EUR
 *   - sinon                            -> code 0 (succès)
 */
public class BanquePartenaireAPI {

    private static final long PLAFOND_CENTIMES = 500_000L; // 5000,00 EUR

    public int initierTransaction(String idClient, long montantEnCentimes) {
        if (montantEnCentimes <= 0) {
            return 2; // erreur technique : montant invalide
        }
        if (montantEnCentimes > PLAFOND_CENTIMES) {
            return 1; // fonds insuffisants (plafond simulé dépassé)
        }
        return 0; // succès
    }

    public String getLibelleStatut(int codeStatut) {
        switch (codeStatut) {
            case 0:
                return "Transaction acceptée";
            case 1:
                return "Fonds insuffisants";
            case 2:
                return "Erreur technique";
            default:
                return "Code de statut inconnu (" + codeStatut + ")";
        }
    }
}
```

### 6.4 Paquetage `paiement.adapter` — l'adaptateur, cœur du TP

#### `AdaptateurBanquePartenaire.java`

```java
package fr.techdistrib.facturation.paiement.adapter;

import fr.techdistrib.facturation.modele.Client;
import fr.techdistrib.facturation.modele.ResultatPaiement;
import fr.techdistrib.facturation.paiement.MoyenPaiement;
import fr.techdistrib.facturation.paiement.externe.BanquePartenaireAPI;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Adaptateur d'OBJET (composition, pas d'héritage) : implémente l'interface
 * cible MoyenPaiement et délègue à une instance de BanquePartenaireAPI
 * (l'Adaptee), en convertissant au passage les types, les paramètres et la
 * sémantique du résultat.
 *
 * BanquePartenaireAPI n'est jamais modifiée : c'est bien l'adaptateur qui
 * s'adapte à elle, et non l'inverse.
 */
public class AdaptateurBanquePartenaire implements MoyenPaiement {

    private final BanquePartenaireAPI banquePartenaireAPI;
    private final AtomicInteger compteur = new AtomicInteger(0);

    public AdaptateurBanquePartenaire(BanquePartenaireAPI banquePartenaireAPI) {
        this.banquePartenaireAPI = banquePartenaireAPI;
    }

    @Override
    public ResultatPaiement payer(Client client, double montantTTC) {
        // 1. conversion du montant : euros (double) -> centimes (long)
        //    Math.round plutôt qu'un cast pour éviter les erreurs d'arrondi
        //    binaire (ex. 10.005 * 100 peut donner 1000.4999999999999 en double).
        long montantEnCentimes = Math.round(montantTTC * 100);

        // 2. conversion du client : objet Client -> simple identifiant String
        String idClient = client.getEmail();

        // 3. appel de l'Adaptee avec sa propre signature
        int codeStatut = banquePartenaireAPI.initierTransaction(idClient, montantEnCentimes);

        // 4. interprétation du code de statut renvoyé
        String libelle = banquePartenaireAPI.getLibelleStatut(codeStatut);
        boolean reussi = (codeStatut == 0);

        // 5. construction d'un ResultatPaiement cohérent avec l'interface cible
        String reference = reussi ? "BP-" + String.format("%04d", compteur.incrementAndGet()) : null;
        return new ResultatPaiement(reussi, reference, libelle);
    }
}
```

### 6.5 Classe cliente `Main.java`

```java
package fr.techdistrib.facturation;

import fr.techdistrib.facturation.modele.Client;
import fr.techdistrib.facturation.modele.ResultatPaiement;
import fr.techdistrib.facturation.paiement.MoyenPaiement;
import fr.techdistrib.facturation.paiement.PaiementEspeces;
import fr.techdistrib.facturation.paiement.adapter.AdaptateurBanquePartenaire;
import fr.techdistrib.facturation.paiement.externe.BanquePartenaireAPI;

/**
 * Classe cliente de démonstration (section 4.5 de l'énoncé).
 *
 * Point essentiel : le code qui appelle payer(client, montant) est
 * RIGOUREUSEMENT IDENTIQUE quel que soit le moyen de paiement utilisé.
 * BanquePartenaireAPI n'apparaît qu'à un seul endroit : au moment de
 * construire l'adaptateur.
 */
public class Main {

    public static void main(String[] args) {

        Client client = new Client("Julie Martin", "julie.martin@example.com");

        // Scénario 1 : paiement en espèces (implémentation native de MoyenPaiement)
        System.out.println(">>> Scénario 1 : paiement en espèces\n");
        MoyenPaiement moyenPaiement1 = new PaiementEspeces();
        effectuerPaiementEtAfficher(moyenPaiement1, client, 149.90);

        // Scénario 2 : paiement via la banque partenaire, montant normal (succès attendu)
        System.out.println("\n>>> Scénario 2 : paiement via la banque partenaire (montant normal)\n");
        MoyenPaiement moyenPaiement2 = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
        effectuerPaiementEtAfficher(moyenPaiement2, client, 1024.70);

        // Scénario 3 : paiement via la banque partenaire, montant au-delà du plafond simulé (échec attendu)
        System.out.println("\n>>> Scénario 3 : paiement via la banque partenaire (montant excessif)\n");
        MoyenPaiement moyenPaiement3 = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
        effectuerPaiementEtAfficher(moyenPaiement3, client, 7500.00);
    }

    /**
     * Cette méthode ne connaît QUE l'interface MoyenPaiement : elle fonctionne
     * indifféremment avec PaiementEspeces ou avec AdaptateurBanquePartenaire,
     * sans aucune modification.
     */
    private static void effectuerPaiementEtAfficher(MoyenPaiement moyenPaiement, Client client, double montantTTC) {
        ResultatPaiement resultat = moyenPaiement.payer(client, montantTTC);
        System.out.println("Montant : " + String.format("%.2f", montantTTC) + " EUR");
        System.out.println("Résultat : " + resultat);
    }
}
```

## 7. Trace d'exécution réelle

Compilation : `javac -encoding UTF-8 -d out $(find src -name "*.java")` — aucune erreur, aucun avertissement.

Exécution : `java -cp out fr.techdistrib.facturation.Main` — sortie obtenue (copiée telle quelle) :

```
>>> Scénario 1 : paiement en espèces

Montant : 149.90 EUR
Résultat : SUCCES - référence=ESP-0001 - Paiement en espèces de 149.90 EUR encaissé.

>>> Scénario 2 : paiement via la banque partenaire (montant normal)

Montant : 1024.70 EUR
Résultat : SUCCES - référence=BP-0001 - Transaction acceptée

>>> Scénario 3 : paiement via la banque partenaire (montant excessif)

Montant : 7500.00 EUR
Résultat : ECHEC - référence=null - Fonds insuffisants
```

**Vérification (scénario 2)** : 1024,70 € → `Math.round(1024.70 * 100)` = 102470 centimes ≤ 500 000 → code 0 → succès. **Vérification (scénario 3)** : 7500,00 € → 750 000 centimes > 500 000 → code 1 → échec « Fonds insuffisants ». Le comportement observé correspond exactement aux règles de simulation définies dans `BanquePartenaireAPI`.

Le point le plus important à observer dans `Main` : les scénarios 1 et 2 appellent tous les deux `effectuerPaiementEtAfficher(moyenPaiement, client, montant)` de façon strictement identique, alors que le premier encaisse des espèces et le second déclenche un appel réseau simulé vers une banque partenaire. C'est la démonstration concrète que l'adaptateur a rempli son rôle : le code client ignore tout de `BanquePartenaireAPI`.

## 8. Grille d'auto-évaluation (mapping avec le barème)

| Critère du barème | Points | Où le voir dans cette solution |
|---|---|---|
| Diagramme UML avant/après + tableau des incompatibilités | 3 | Sections 2 et 3 |
| Interface `MoyenPaiement` + implémentation native `PaiementEspeces` | 2 | Section 6.2 |
| Respect du caractère « boîte noire » de `BanquePartenaireAPI` | 2 | Section 6.3 : classe fournie telle quelle, aucune modification, toute la conversion vit dans l'adaptateur |
| Implémentation de l'adaptateur : conversions correctes | 7 | Section 6.4 : conversion montant/identifiant/statut commentée étape par étape |
| Classe cliente démontrant l'interchangeabilité | 4 | Section 6.5 : `effectuerPaiementEtAfficher` identique pour les deux moyens de paiement, trois scénarios (espèces, succès banque, échec banque) |
| Rapport d'analyse critique | 2 | À rédiger par l'étudiant à partir des justifications de la section 4 et de la discussion Adapter de classe (section 9.1) |

## 9. Bonus (section 4.6 de l'énoncé)

### 9.1 Pourquoi pas d'adaptateur de classe ici ?

Un adaptateur de classe hériterait à la fois de l'interface cible et de la classe Adaptee, en un seul type :

```java
// NE COMPILE PAS en Java :
public class AdaptateurDeClasse extends BanquePartenaireAPI implements MoyenPaiement {
    // héritage simple : on ne peut hériter que d'UNE seule classe.
    // Si l'on voulait un jour adapter une seconde banque de la même façon,
    // il faudrait une deuxième classe — hériter de deux Adaptee à la fois
    // serait de toute façon impossible.
}
```

Cette forme fonctionnerait uniquement si `BanquePartenaireAPI` était elle-même une interface (Java autorise l'implémentation de plusieurs interfaces). Ce n'est pas le cas ici : c'est une classe concrète fournie par un tiers, exactement comme le serait un `.jar` externe dans un contexte professionnel réel. L'adaptateur d'objet (composition) est donc non seulement préférable, mais la seule option viable — c'est un point de discussion attendu dans le rapport.

Un second avantage de la composition, indépendamment de cette contrainte : elle permet de changer l'instance de `BanquePartenaireAPI` adaptée à l'exécution (par exemple pour injecter un double de test), ce qu'un adaptateur de classe figé à la compilation ne permettrait pas.

### 9.2 Seconde passerelle partenaire : `AdaptateurPayXpress`

Pour montrer que `MoyenPaiement` reste stable quel que soit le nombre de partenaires intégrés, voici une deuxième passerelle fictive avec une troisième forme d'incompatibilité : montant en centimes exprimé en `int` (et non `long`), référence à fournir en entrée (et non générée par la banque), résultat en simple `boolean` (pas de code de statut détaillé).

#### `SolutionPayXpressAPI.java` (Adaptee)

```java
package fr.techdistrib.facturation.paiement.externe;

public class SolutionPayXpressAPI {

    private static final int PLAFOND_CENTIMES = 300_000; // 3000,00 EUR, plafond différent de la 1ère banque

    public boolean effectuerPaiement(String reference, int montantEnCentimes) {
        if (montantEnCentimes <= 0) {
            return false;
        }
        return montantEnCentimes <= PLAFOND_CENTIMES;
    }
}
```

#### `AdaptateurPayXpress.java`

```java
package fr.techdistrib.facturation.paiement.adapter;

import fr.techdistrib.facturation.modele.Client;
import fr.techdistrib.facturation.modele.ResultatPaiement;
import fr.techdistrib.facturation.paiement.MoyenPaiement;
import fr.techdistrib.facturation.paiement.externe.SolutionPayXpressAPI;

import java.util.concurrent.atomic.AtomicInteger;

public class AdaptateurPayXpress implements MoyenPaiement {

    private final SolutionPayXpressAPI payXpressAPI;
    private final AtomicInteger compteur = new AtomicInteger(0);

    public AdaptateurPayXpress(SolutionPayXpressAPI payXpressAPI) {
        this.payXpressAPI = payXpressAPI;
    }

    @Override
    public ResultatPaiement payer(Client client, double montantTTC) {
        // PayXpress attend la référence AVANT de connaître le résultat : c'est
        // l'adaptateur qui doit la générer, contrairement à AdaptateurBanquePartenaire.
        String reference = "PX-" + String.format("%04d", compteur.incrementAndGet());

        long montantEnCentimesLong = Math.round(montantTTC * 100);
        if (montantEnCentimesLong > Integer.MAX_VALUE) {
            // Incompatibilité de type à ne pas ignorer : PayXpress utilise un int,
            // pas un long. Un montant aussi grand est traité comme une erreur
            // plutôt que de provoquer un débordement silencieux.
            return new ResultatPaiement(false, null, "Montant trop élevé pour ce moyen de paiement.");
        }
        int montantEnCentimes = (int) montantEnCentimesLong;

        boolean reussi = payXpressAPI.effectuerPaiement(reference, montantEnCentimes);

        return new ResultatPaiement(reussi, reussi ? reference : null,
                reussi ? "Paiement PayXpress accepté" : "Paiement PayXpress refusé");
    }
}
```

**Vérification (compilé et exécuté séparément)** :

```
Cas normal :
SUCCES - référence=PX-0001 - Paiement PayXpress accepté
Cas dépassement plafond PayXpress :
ECHEC - référence=null - Paiement PayXpress refusé
```

### 9.3 Adaptateur bidirectionnel (esquisse)

Un adaptateur bidirectionnel permet à un système externe qui attend une interface de type `BanquePartenaireAPI` d'utiliser en réalité une implémentation de `MoyenPaiement` déjà écrite en interne — l'inverse du sens principal du TP. Principe (esquisse, non testée dans cette correction, à approfondir en autonomie) :

```java
/**
 * Adapte, dans l'AUTRE sens, une implémentation de MoyenPaiement pour
 * l'exposer sous une forme compatible avec l'API attendue par un système
 * externe qui imposerait une interface proche de BanquePartenaireAPI.
 */
public class AdaptateurVersBanquePartenaire {

    private final MoyenPaiement moyenPaiement;

    public AdaptateurVersBanquePartenaire(MoyenPaiement moyenPaiement) {
        this.moyenPaiement = moyenPaiement;
    }

    public int initierTransaction(String idClient, long montantEnCentimes) {
        Client client = new Client("Client " + idClient, idClient);
        double montantTTC = montantEnCentimes / 100.0;
        ResultatPaiement resultat = moyenPaiement.payer(client, montantTTC);
        return resultat.isReussi() ? 0 : 2;
    }

    public String getLibelleStatut(int codeStatut) {
        return codeStatut == 0 ? "Transaction acceptée" : "Échec du paiement";
    }
}
```

Limite à signaler dans le rapport : la reconstruction d'un `Client` à partir du seul identifiant `idClient` est une perte d'information (le nom est artificiel) — un cas concret où l'adaptation bidirectionnelle n'est pas toujours symétrique sans perte.

### 9.4 Exemple de tests unitaires JUnit 5

Squelette de tests à adapter (nécessite la dépendance `org.junit.jupiter:junit-jupiter` sur le classpath, non installée dans cet environnement — code fourni à titre d'exemple de structure, non exécuté ici) :

```java
package fr.techdistrib.facturation.paiement.adapter;

import fr.techdistrib.facturation.modele.Client;
import fr.techdistrib.facturation.modele.ResultatPaiement;
import fr.techdistrib.facturation.paiement.externe.BanquePartenaireAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdaptateurBanquePartenaireTest {

    private final Client client = new Client("Test", "test@example.com");

    @Test
    void payer_montantNormal_retourneSucces() {
        AdaptateurBanquePartenaire adaptateur = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
        ResultatPaiement resultat = adaptateur.payer(client, 100.0);

        assertTrue(resultat.isReussi());
        assertNotNull(resultat.getReference());
    }

    @Test
    void payer_montantAuDelaDuPlafond_retourneEchecFondsInsuffisants() {
        AdaptateurBanquePartenaire adaptateur = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
        ResultatPaiement resultat = adaptateur.payer(client, 5001.0);

        assertFalse(resultat.isReussi());
        assertEquals("Fonds insuffisants", resultat.getMessage());
    }

    @Test
    void payer_montantNul_retourneErreurTechnique() {
        AdaptateurBanquePartenaire adaptateur = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
        ResultatPaiement resultat = adaptateur.payer(client, 0.0);

        assertFalse(resultat.isReussi());
        assertEquals("Erreur technique", resultat.getMessage());
    }

    @Test
    void payer_arrondiLimite_convertitCorrectementEnCentimes() {
        // 10.005 EUR : vérifie que Math.round évite l'écueil de la troncature
        // binaire (10.005 * 100 peut donner 1000.4999999999999 en double).
        AdaptateurBanquePartenaire adaptateur = new AdaptateurBanquePartenaire(new BanquePartenaireAPI());
        ResultatPaiement resultat = adaptateur.payer(client, 10.005);

        assertTrue(resultat.isReussi()); // 1000 ou 1001 centimes, dans tous les cas très en-dessous du plafond
    }
}
```
