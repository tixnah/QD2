# TP - Le patron de conception Facade appliqué à un système de facturation

|   |   |
|---|---|
| **Public** | BUT Informatique, 2ᵉ année |
| **Langage** | Java (JDK 17+), IDE au choix (IntelliJ IDEA, Eclipse…) |
| **Pré-requis** | Programmation orientée objet en Java (classes, interfaces, exceptions), lecture d'un diagramme de classes UML |
| **Domaine visé** | Patrons de conception (design patterns) , patron structurel Facade |
| **Livrables** | Code source, diagramme UML, court rapport (voir section 6) |

## 1. Objectifs pédagogiques

À l'issue de ce TP, vous serez capable de :

- expliquer le rôle et l'intérêt du patron de conception Facade (réduction du couplage, simplification de l'interface offerte au client) ;
- identifier, dans un système existant, un sous-système complexe candidat à l'introduction d'une façade ;
- concevoir et représenter, à l'aide d'un diagramme de classes UML, l'architecture avant/après application du patron ;
- implémenter en Java une façade orchestrant plusieurs classes métier indépendantes ;
- justifier, dans un rapport court, les bénéfices obtenus en matière de maintenabilité et de couplage.


## 2. Rappel : le patron de conception Facade

Le patron Facade est un patron structurel du GoF (Gang of Four). Il fournit une interface unifiée à un ensemble d'interfaces d'un sous-système. La façade définit une interface de plus haut niveau qui rend le sous-système plus facile à utiliser.

Sans façade, le client doit connaître et orchestrer lui-même chacune des classes du sous-système, ce qui crée un couplage fort et duplique la logique d'orchestration partout où elle est utilisée. Avec la façade, le client ne dépend plus que d'un point d'entrée unique ; les classes du sous-système restent, elles, accessibles directement si un cas d'usage avancé le justifie , la façade simplifie sans interdire.

Schéma de principe :

```
   Client  ───────▶  Facade    ───────▶  ClasseA (sous-système)
                            │  ─────────▶  ClasseB (sous-système)
                            │  ─────────▶  ClasseC (sous-système)
```

## 3. Contexte : la facturation chez TechDistrib

TechDistrib est une PME qui distribue du matériel informatique aux professionnels. Lorsqu'une commande est validée, plusieurs traitements indépendants doivent être enchaînés pour produire et diffuser la facture correspondante :

1. vérifier la disponibilité en stock de chaque article commandé ;
2. calculer la remise éventuelle du client (les clients « fidèles » bénéficient d'un taux préférentiel) ;
3. calculer la TVA applicable au montant hors taxes ;
4. générer le document de facture (texte structuré) ;
5. envoyer la facture par courriel au client ;
6. enregistrer l'écriture comptable correspondante dans le journal des ventes.

Actuellement, ces six étapes sont codées « en dur » dans chaque module qui a besoin d'émettre une facture (module de caisse, module de vente en ligne, module de facturation différée…). Le code est dupliqué, l'ordre des opérations est parfois incohérent d'un module à l'autre, et toute évolution (ajout d'une étape, changement de taux de TVA…) impose de modifier plusieurs endroits du code.

**Votre mission : introduire une façade FactureFacade qui centralise cette orchestration et n'expose au client qu'une seule opération métier : émettre une facture.**

## 4. Travail demandé

### 4.1 Analyse (avant de coder)

Produisez un diagramme de classes UML représentant :

- la situation initiale, sans façade (le client dépendant directement de chaque service) ;
- la situation cible, avec la façade FactureFacade comme unique point d'entrée pour le client.

Le tableau ci-dessous récapitule les classes à concevoir et les signatures minimales attendues. Vous êtes libres d'ajouter des attributs, constructeurs ou méthodes utilitaires tant que ces signatures sont respectées.

| Classe | Rôle | Signature(s) principale(s) attendue(s) |
|---|---|---|
| Article | modèle | référence, désignation, prixUnitaireHT |
| LigneFacture | modèle | article, quantité |
| Client | modèle | nom, email, fidèle (boolean) |
| StockService | sous-système | `boolean verifierDisponibilite(Article a, int quantite)` |
| RemiseService | sous-système | `double calculerRemise(Client c, double montantHT)` |
| TaxeService | sous-système | `double calculerTVA(double montantHT)` |
| GenerateurFacture | sous-système | `String genererFacture(Client c, List<LigneFacture> lignes, double ht, double remise, double tva, double ttc)` |
| EmailService | sous-système | `void envoyerFacture(String email, String contenu)` |
| ComptabiliteService | sous-système | `void enregistrerEcriture(String reference, double montantTTC)` |
| FactureFacade | façade | `FactureResultat emettreFacture(Client c, List<LigneFacture> lignes)` |

### 4.2 Implémentation du sous-système

Créez le paquetage `fr.techdistrib.facturation.soussysteme` et implémentez-y les classes de service (StockService, RemiseService, TaxeService, GenerateurFacture, EmailService, ComptabiliteService), ainsi que le paquetage `fr.techdistrib.facturation.modele` pour les classes Article, LigneFacture et Client.

Règles métier à respecter :

- le taux de TVA est fixé à 20 % (le rendre configurable est un bonus) ;
- un client « fidèle » bénéficie de 10 % de remise sur le montant HT, sinon 0 % ;
- si un article n'est pas disponible en quantité suffisante, la facturation ne doit pas aboutir (voir 4.3, gestion des erreurs) ;
- EmailService et ComptabiliteService peuvent se contenter d'afficher leur action sur la sortie standard (pas de véritable envoi de courriel ni de base de données à implémenter).

*Chaque classe de service doit rester indépendante des autres : StockService ne doit rien savoir de EmailService, par exemple. C'est cette indépendance que la façade viendra ensuite orchestrer.*

### 4.3 Implémentation de la façade

Créez la classe FactureFacade dans le paquetage `fr.techdistrib.facturation.facade`. Elle reçoit dans son constructeur une instance de chacun des services du sous-système (injection par constructeur) et expose une unique méthode publique :

```java
public class FactureFacade {

    public FactureFacade(StockService stock, RemiseService remise,
                          TaxeService taxe, GenerateurFacture generateur,
                          EmailService email, ComptabiliteService compta) {
        // ...
    }

    public FactureResultat emettreFacture(Client client,
                                           List<LigneFacture> lignes)
            throws StockInsuffisantException {
        // 1. vérifier le stock de chaque ligne
        // 2. calculer le montant HT
        // 3. calculer la remise
        // 4. calculer la TVA
        // 5. générer le document de facture
        // 6. envoyer la facture par courriel
        // 7. enregistrer l'écriture comptable
        // 8. retourner un FactureResultat récapitulatif
    }
}
```

Créez une exception métier StockInsuffisantException (héritant d'Exception ou de RuntimeException, à vous de justifier le choix dans le rapport) levée lorsqu'un article commandé n'est pas disponible en quantité suffisante. La façade doit interrompre le traitement avant toute génération de facture, envoi de courriel ou écriture comptable dans ce cas.

### 4.4 Classe cliente de démonstration

Écrivez une classe Main (ou un test) qui :

1. construit les services du sous-système et la façade ;
2. émet une facture pour une commande valide et affiche le résultat ;
3. tente d'émettre une facture pour une commande dont un article est en rupture de stock, et affiche/gère l'exception obtenue.

Le code de cette classe ne doit à aucun moment appeler directement StockService, RemiseService, TaxeService, GenerateurFacture, EmailService ou ComptabiliteService : c'est précisément ce que la façade doit éviter au client.

### 4.5 Pour aller plus loin (bonus, optionnel)

- écrire des tests unitaires JUnit 5 pour FactureFacade (cas nominal et cas de rupture de stock) ;
- rendre le taux de TVA et le taux de remise configurables (fichier de configuration ou constructeur paramétré) ;
- ajouter une seconde façade FactureExpressFacade qui émet une facture simplifiée sans remise ni envoi de courriel, pour illustrer qu'un même sous-système peut être exposé par plusieurs façades adaptées à des besoins différents ;
- comparer, dans le rapport, le patron Facade avec le patron Adapter : en quoi leurs objectifs diffèrent-ils bien qu'ils se ressemblent structurellement ?

## 5. Organisation du code source suggérée

```
src/
└── fr/techdistrib/facturation/
    ├── modele/        Article, LigneFacture, Client, FactureResultat
    ├── soussysteme/   StockService, RemiseService, TaxeService,
    │                  GenerateurFacture, EmailService, ComptabiliteService,
    │                  StockInsuffisantException
    ├── facade/        FactureFacade
    └── Main.java
```

## 6. Livrables attendus

- l'ensemble du code source Java, organisé selon les paquetages ci-dessus (archive .zip ou dépôt Git) ;
- le diagramme de classes UML avant/après (image ou PDF) ;
- un rapport d'une page maximum expliquant les choix de conception effectués et les bénéfices constatés de l'introduction de la façade.

## 7. Modalités d'évaluation

Le TP est noté sur 20 points selon le barème indicatif suivant :

| Critère d'évaluation | Points |
|---|---|
| Diagramme UML (avant / après introduction de la façade) | 3 |
| Découpage du sous-système : cohérence et responsabilité unique de chaque classe | 4 |
| Implémentation de la façade : masque effectivement la complexité, point d'entrée unique | 6 |
| Gestion des cas d'erreur (rupture de stock, article inconnu, etc.) | 3 |
| Classe cliente de démonstration, fonctionnelle et lisible | 2 |
| Rapport d'analyse critique | 2 |
| **Total** | **20** |
