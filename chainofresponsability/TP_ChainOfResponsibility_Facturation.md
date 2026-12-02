# TP - Le patron de conception Chain of Responsibility appliqué à un système de facturation

| | |
|---|---|
| **Public** | BUT Informatique, 2ᵉ année |
| **Langage** | Java (JDK 17+), IDE IntelliJ IDEA |
| **Pré-requis** | Programmation orientée objet en Java (classes abstraites, héritage), notion de patron de conception (les TP Facade et Adapter sont de bons prérequis) |
| **Domaine visé** | Patrons de conception (design patterns) : patron comportemental Chain of Responsibility |
| **Livrables** | Code source, diagramme UML, court rapport (voir section 7) |

## 1. Objectifs pédagogiques

À l'issue de ce TP, vous serez capable de :

- expliquer le rôle et l'intérêt du patron de conception Chain of Responsibility (découpler l'émetteur d'une requête de son ou ses destinataires potentiels) ;
- construire une chaîne de traitement dynamique où chaque maillon décide seul de traiter la requête ou de la transmettre au suivant ;
- implémenter en Java une chaîne de responsabilité à l'aide d'une classe abstraite définissant une méthode modèle (template method) ;
- apprécier la flexibilité du patron : ajouter, retirer ou réordonner des maillons sans modifier le code client ni les autres maillons ;
- distinguer ce patron comportemental des patrons structurels déjà étudiés (Facade, Adapter) et savoir choisir le bon patron selon le problème posé.

*Ce TP mobilise les compétences « Concevoir et développer des solutions applicatives » et « Optimiser des applications informatiques » du référentiel BUT Informatique.*

## 2. Rappel : le patron de conception Chain of Responsibility

Chain of Responsibility (chaîne de responsabilité) est un patron comportemental du GoF, à la différence de Facade et Adapter, vus dans les TP précédents, qui sont des patrons structurels. Il permet de faire circuler une requête le long d'une chaîne de gestionnaires (handlers) : chaque gestionnaire décide, indépendamment des autres, s'il traite la requête ou s'il la transmet au suivant.

L'émetteur de la requête ne connaît que le premier maillon de la chaîne ; il ignore combien de gestionnaires existent, dans quel ordre ils sont enchaînés, et lequel finira par traiter la requête. Cette absence de couplage entre l'émetteur et les récepteurs concrets est ce qui distingue ce patron d'un simple if/else en cascade codé dans le client : dans une chaîne de responsabilité, chaque règle de traitement est isolée dans son propre objet, et la chaîne elle-même peut être reconfigurée sans toucher au code qui l'utilise.

Schéma de principe :

```
  Client ──▶ Handler1 ──successeur──▶ Handler2 ──successeur──▶ Handler3 ──▶ ...

  Chaque Handler :
    - reçoit la requête ;
    - la traite lui-même si c'est de sa responsabilité ;
    - sinon la transmet à son successeur (s'il existe).
```

## 3. Contexte : validation des factures fournisseurs chez TechDistrib

TechDistrib (la même PME que les TP précédents) reçoit des factures de ses fournisseurs, qui doivent être validées avant d'être mises en paiement. Selon le montant de la facture, un niveau hiérarchique différent est habilité à la valider seul :

| Niveau (handler) | Plafond de validation autonome | Rôle |
|---|---|---|
| **AgentComptable** | 0 € - 500 € | Validation courante, factures de faible montant |
| **ResponsableComptable** | 500,01 € - 5 000 € | Engagements de montant intermédiaire |
| **DirecteurFinancier** | 5 000,01 € - 20 000 € | Engagements significatifs |
| **DirectionGenerale** | au-delà de 20 000 € | Dernier maillon : approuve toujours, garantit qu'une demande n'est jamais laissée sans réponse |

Actuellement, cette règle est codée sous la forme d'une longue cascade de if/else if dans le service qui reçoit les factures : si montant ≤ 500 alors agent, sinon si montant ≤ 5000 alors responsable, sinon si montant ≤ 20000 alors directeur, sinon direction générale. Ce code est rigide : ajouter un niveau intermédiaire, changer un plafond, ou faire dépendre la validation d'un autre critère que le montant (par exemple un fournisseur à surveiller particulièrement) oblige à modifier ce bloc de code à chaque fois.

**Votre mission : remplacer cette cascade par une chaîne de responsabilité, où chaque niveau hiérarchique est un objet indépendant, capable de décider seul s'il valide la facture ou s'il la transmet au niveau suivant.**

## 4. Travail demandé

### 4.1 Analyse

Produisez :

- un diagramme de classes représentant la classe abstraite du gestionnaire, ses sous-classes concrètes, et le chaînage entre elles (association « successeur ») ;
- un diagramme de séquence illustrant la propagation d'une demande d'approbation de 8 000 € : elle doit être refusée successivement par AgentComptable et ResponsableComptable avant d'être acceptée par DirecteurFinancier.

### 4.2 Classes modèle

Créez le paquetage `fr.techdistrib.facturation.approbation.modele` contenant :

- DemandeApprobation : référence, nom du fournisseur, montant, description ;
- ResultatApprobation : approuve (boolean), approbateur (String, nom du niveau ayant traité la demande), message.

### 4.3 Le gestionnaire abstrait

Créez, dans le paquetage `fr.techdistrib.facturation.approbation`, la classe abstraite suivante. Elle définit le chaînage (attribut successeur) et une méthode modèle traiter(...) qui orchestre la décision « je traite » / « je transmets », c'est la seule méthode que le client appellera, sur le premier maillon de la chaîne :

```java
public abstract class ApprobateurFacture {

    private ApprobateurFacture successeur;

    public void setSuccesseur(ApprobateurFacture successeur) {
        this.successeur = successeur;
    }

    public final ResultatApprobation traiter(DemandeApprobation demande) {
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

*Remarque de conception : traiter(...) est déclarée final. C'est volontaire : c'est la méthode modèle (template method) qui garantit que tous les gestionnaires appliquent la même logique de propagation ; seules les règles peutApprouver(...) et approuver(...) varient d'une sous-classe à l'autre.*

### 4.4 Les quatre niveaux d'approbation

Implémentez, dans le paquetage `fr.techdistrib.facturation.approbation.niveaux`, les quatre sous-classes concrètes AgentComptable, ResponsableComptable, DirecteurFinancier et DirectionGenerale, chacune avec son propre plafond (voir tableau section 3). DirectionGenerale n'a pas de plafond : peutApprouver(...) y renvoie toujours true, ce qui garantit qu'une demande finit toujours par être traitée, quelle que soit la longueur de la chaîne construite par le client.

### 4.5 Classe cliente de démonstration

Écrivez une classe Main qui :

1. construit la chaîne en reliant les quatre niveaux dans l'ordre croissant d'autorité (agent → responsable → directeur → direction générale), à l'aide de setSuccesseur(...) ;
2. soumet au premier maillon plusieurs demandes d'approbation de montants différents (par exemple 300 €, 3 000 €, 15 000 € et 50 000 €) ;
3. affiche, pour chaque demande, le ResultatApprobation obtenu, en particulier le niveau qui a effectivement approuvé la facture.

Le code qui soumet une demande (moyenPaiement.traiter(demande), en réalité premierMaillon.traiter(demande)) ne doit jamais changer selon le montant : c'est la chaîne elle-même, construite une seule fois, qui détermine quel niveau traite quelle demande.

### 4.6 Pour aller plus loin (bonus, optionnel)

- ajoutez un maillon supplémentaire ControleFournisseur, placé en tête de chaîne, qui interrompt le traitement (retourne un ResultatApprobation refusé) si le fournisseur figure sur une liste noire, indépendamment du montant, pour montrer que le critère de passage au maillon suivant n'est pas nécessairement lié au montant ;
- construisez la chaîne à partir d'une List<ApprobateurFacture> parcourue dynamiquement (plutôt que des appels setSuccesseur(...) écrits en dur), pour illustrer qu'elle peut être configurée sans recompiler le code client ;
- journalisez (affichage sur la sortie standard) chaque maillon traversé par une demande avant sa décision finale, à des fins de traçabilité ;
- dans le rapport, comparez Chain of Responsibility avec Facade et Adapter, étudiés dans les TP précédents : lequel utiliseriez-vous pour orchestrer un enchaînement fixe d'étapes connues à l'avance ? Lequel pour intégrer une bibliothèque tierce incompatible ? Lequel pour un traitement dont le nombre d'étapes peut varier et dont chacune peut interrompre le flux ?

## 5. Organisation du code source suggérée

```
src/
└── fr/techdistrib/facturation/
    └── approbation/
        ├── modele/          DemandeApprobation, ResultatApprobation
        ├── ApprobateurFacture.java   (gestionnaire abstrait)
        └── niveaux/
            ├── AgentComptable.java
            ├── ResponsableComptable.java
            ├── DirecteurFinancier.java
            └── DirectionGenerale.java
    Main.java
```

## 6. Livrables attendus

- l'ensemble du code source Java, organisé selon les paquetages ci-dessus (archive .zip ou dépôt Git) ;
- le diagramme de classes et le diagramme de séquence demandés en 4.1 ;
- un rapport d'une page maximum expliquant la construction de la chaîne et comparant ce patron avec Facade et Adapter.

## 7. Modalités d'évaluation

Le TP est noté sur 20 points selon le barème indicatif suivant :

| Critère d'évaluation | Points |
|---|---|
| Diagramme UML (chaîne) + diagramme de séquence illustrant la propagation d'une demande | 3 |
| Classe abstraite ApprobateurFacture : chaînage (successeur) et méthode modèle (template method) bien conçus | 5 |
| Implémentation correcte des 4 niveaux d'approbation et de leurs plafonds respectifs | 5 |
| Construction de la chaîne et classe cliente démontrant plusieurs montants, dont un cas géré par chaque niveau | 4 |
| Robustesse : la chaîne traite toujours la demande (fin de chaîne prise en charge par la Direction générale) | 1 |
| Rapport d'analyse critique | 2 |
| **Total** | **20** |
