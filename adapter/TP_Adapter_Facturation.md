# TP - Le patron de conception Adapter appliqué à un système de facturation


| | |
|---|---|
| **Public** | BUT Informatique, 2ᵉ année |
| **Langage** | Java (JDK 17+), IDE : IntelliJ IDEA |
| **Pré-requis** | Programmation orientée objet en Java (interfaces, composition), notion de patron de conception (le TP Facade est un bon prérequis) |
| **Domaine visé** | Patrons de conception (design patterns) , patron structurel Adapter |
| **Livrables** | Code source, diagramme UML, court rapport (voir section 7) |

## 1. Objectifs pédagogiques

À l'issue de ce TP, vous serez capable de :

- expliquer le rôle et l'intérêt du patron de conception Adapter (rendre compatibles deux interfaces incompatibles, sans modifier le code existant de part et d'autre) ;
- distinguer une interface cible (Target), attendue par le code client, d'une classe existante incompatible (Adaptee) ;
- choisir entre adaptateur d'objet (par composition) et adaptateur de classe (par héritage), et justifier ce choix en Java ;
- implémenter en Java un adaptateur qui convertit types, signatures et sémantique entre deux interfaces ;
- évaluer les bénéfices du patron du point de vue du principe ouvert/fermé (Open/Closed) : intégrer un nouveau composant sans modifier le code client ni le composant tiers.

## 2. Rappel : le patron de conception Adapter

L'Adapter (ou Wrapper) est un patron structurel du GoF. Il convertit l'interface d'une classe en une autre interface attendue par le client, ce qui permet à des classes normalement incompatibles de collaborer sans que l'une ou l'autre n'ait à être modifiée.

On distingue deux formes :

- l'adaptateur d'objet (composition) : l'adaptateur implémente l'interface cible (Target) et détient une référence vers l'objet à adapter (Adaptee), vers lequel il délègue les appels après conversion. C'est la forme à privilégier en Java ;
- l'adaptateur de classe (héritage) : l'adaptateur hérite à la fois de l'interface cible et de la classe Adaptee. En Java, l'héritage multiple de classes concrètes étant impossible, cette forme n'est réalisable que si Adaptee est elle-même une interface , ce qui n'est pas le cas dans ce TP (voir section 4.6).

Schéma de principe (adaptateur d'objet) :

```
  Client ────────▶ Target (interface)
                       ▲
                       │ implémente
                    Adapter ──────has-a─────▶ Adaptee
                                              (classe existante,
                                               interface incompatible,
                                               non modifiable)
```

## 3. Contexte : intégrer une passerelle de paiement partenaire

TechDistrib (la même PME que le TP précédent sur le patron Facade) a défini en interne une interface que tout moyen de paiement doit respecter pour être utilisé par son processus de facturation :

```java
public interface MoyenPaiement {
    ResultatPaiement payer(Client client, double montantTTC);
}
```

Le service comptabilité signe un partenariat avec une banque qui impose sa propre bibliothèque cliente, livrée telle quelle et non modifiable (typique d'une intégration avec un système tiers) :

```java
public class BanquePartenaireAPI {
    public int initierTransaction(String idClient, long montantEnCentimes) { ... }
    public String getLibelleStatut(int codeStatut) { ... }
}
```

Cette classe impose des contraintes très différentes de MoyenPaiement : montant exprimé en centimes sous forme de long (et non en euros sous forme de double), identification du client par une simple chaîne de caractères (et non par l'objet Client), et un code de statut entier à interpréter (0 = succès, 1 = fonds insuffisants, 2 = erreur technique) plutôt qu'un objet métier.

**Contrainte du TP : le processus de facturation (le code client) ne doit subir aucune modification pour accueillir ce nouveau moyen de paiement ; il continue de manipuler uniquement l'interface MoyenPaiement. Votre mission : écrire l'adaptateur qui rend BanquePartenaireAPI utilisable là où une MoyenPaiement est attendue.**

## 4. Travail demandé

### 4.1 Analyse

Produisez un diagramme de classes représentant la situation avant (le client ne peut pas utiliser BanquePartenaireAPI directement) et après (le client utilise MoyenPaiement, l'adaptateur fait le lien). Complétez ensuite le tableau des incompatibilités ci-dessous à partir du code fourni en section 3 : il doit vous servir de cahier des charges pour l'adaptateur.

| Aspect | Côté MoyenPaiement (Target, attendu) | Côté BanquePartenaireAPI (Adaptee, fourni) |
|---|---|---|
| **Montant à régler** | double, en euros (ex. 1024.70) | long, en centimes (ex. 102470) |
| **Identification du client** | objet Client (nom, email, fidélité…) | simple identifiant String (ex. l'email) |
| **Déclenchement du paiement** | `payer(Client, double) : ResultatPaiement` | `initierTransaction(String, long) : int` |
| **Résultat renvoyé** | objet ResultatPaiement (réussi, référence, message) | code entier (0, 1, 2) à interpréter via `getLibelleStatut(int)` |

### 4.2 Interface cible et implémentation de référence

Créez le paquetage `fr.techdistrib.facturation.paiement` contenant :

- l'interface MoyenPaiement (Target), telle que donnée en section 3 ;
- la classe ResultatPaiement (modèle) : boolean reussi, String reference, String message ;
- une implémentation native PaiementEspeces implements MoyenPaiement, qui ne nécessite aucune adaptation , elle sert de référence pour vérifier que votre interface cible est correctement définie avant d'attaquer la partie adaptateur.

### 4.3 L'Adaptee, fourni tel quel

*Recopiez la classe BanquePartenaireAPI donnée en section 3 dans le paquetage `fr.techdistrib.facturation.paiement.externe`, en simulant son comportement (par exemple : statut 0 si le montant est inférieur à un plafond, 1 sinon, ou toute autre règle simple et déterministe pour pouvoir tester les différents cas). Cette classe représente du code tiers : dans un projet réel, vous ne pourriez pas la modifier (bibliothèque livrée en .jar, contrat avec le partenaire, etc.). Vous ne devez donc à aucun moment changer sa signature ni son comportement pour la faire correspondre à MoyenPaiement , c'est tout le rôle de l'adaptateur.*

### 4.4 Implémentation de l'adaptateur

C'est le cœur du TP. Créez, dans le paquetage `fr.techdistrib.facturation.paiement.adapter`, la classe suivante :

```java
public class AdaptateurBanquePartenaire implements MoyenPaiement {

    public AdaptateurBanquePartenaire(BanquePartenaireAPI banquePartenaireAPI) {
        // adaptateur d'objet : composition, pas d'héritage
    }

    @Override
    public ResultatPaiement payer(Client client, double montantTTC) {
        // 1. convertir montantTTC (double, euros) en centimes (long)
        // 2. convertir client en identifiant String attendu par l'Adaptee
        // 3. appeler banquePartenaireAPI.initierTransaction(...)
        // 4. interpréter le code de statut renvoyé (0 / 1 / 2)
        // 5. construire et retourner un ResultatPaiement cohérent
    }
}
```

Points de vigilance : les arrondis lors de la conversion euros → centimes (utilisez Math.round, pas de simple cast), et la traduction de chaque code de statut en un ResultatPaiement exploitable (message lisible, y compris pour le code 2 « erreur technique » que vous choisirez de traiter comme un échec).

### 4.5 Classe cliente de démonstration

Écrivez une classe Main qui :

1. déclare une variable de type MoyenPaiement et l'utilise successivement avec une instance de PaiementEspeces, puis avec un AdaptateurBanquePartenaire enveloppant une BanquePartenaireAPI ;
2. appelle payer(client, montant) de la même façon dans les deux cas, sans jamais faire référence explicitement à BanquePartenaireAPI ailleurs qu'au moment de construire l'adaptateur ;
3. affiche le ResultatPaiement obtenu dans chaque cas, y compris un cas déclenchant un statut d'échec côté banque partenaire.

Le code qui appelle payer(...) ne doit jamais changer selon le moyen de paiement utilisé : c'est la preuve que l'adaptateur a rempli son rôle.

### 4.6 Pour aller plus loin (bonus, optionnel)

- expliquez, dans le rapport, pourquoi un adaptateur de classe (par héritage) n'est pas réalisable ici en Java pour adapter BanquePartenaireAPI, alors qu'il le serait si l'Adaptee était une interface plutôt qu'une classe concrète ;
- intégrez une seconde passerelle fictive (par exemple SolutionPayXpressAPI, avec une interface encore différente) via un second adaptateur AdaptateurPayXpress, afin de montrer que MoyenPaiement reste stable quel que soit le nombre de partenaires intégrés ;
- écrivez un adaptateur bidirectionnel qui expose, à l'inverse, une implémentation de MoyenPaiement existante sous la forme attendue par une API externe imposant sa propre interface ;
- écrivez des tests unitaires JUnit 5 pour AdaptateurBanquePartenaire couvrant chaque code de statut (0, 1, 2) et vérifiant les conversions de montant aux arrondis limites (ex. 10,005 €).

## 5. Organisation du code source suggérée

```
src/
└── fr/techdistrib/facturation/
    ├── modele/        Client, ResultatPaiement
    └── paiement/
        ├── MoyenPaiement.java          (Target)
        ├── PaiementEspeces.java        (implémentation native)
        ├── externe/
        │   └── BanquePartenaireAPI.java  (Adaptee, fourni, non modifiable)
        └── adapter/
            └── AdaptateurBanquePartenaire.java
    Main.java
```

## 6. Livrables attendus

- l'ensemble du code source Java, organisé selon les paquetages ci-dessus (archive .zip ou dépôt Git) ;
- le diagramme de classes UML avant/après et le tableau des incompatibilités complété ;
- un rapport d'une page maximum expliquant les choix de conversion effectués et discutant l'alternative « adaptateur de classe ».

## 7. Modalités d'évaluation

Le TP est noté sur 20 points selon le barème indicatif suivant :

| Critère d'évaluation | Points |
|---|---|
| Diagramme UML avant / après + tableau des incompatibilités Target / Adaptee | 3 |
| Interface MoyenPaiement et implémentation native de référence (PaiementEspeces) | 2 |
| Respect du caractère « boîte noire » de BanquePartenaireAPI (code non modifié) | 2 |
| Implémentation de l'adaptateur : conversions correctes (montant, identifiant, statut) | 7 |
| Classe cliente démontrant l'interchangeabilité des moyens de paiement sans la modifier | 4 |
| Rapport d'analyse critique | 2 |
| **Total** | **20** |
