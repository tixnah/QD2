# Corrigé détaillé , TP « Le patron de conception Facade appliqué à un système de facturation »

> BUT Informatique , 2ᵉ année · Corrigé du TP décrit dans `TP_Facade_Facturation.docx`.
> Le code ci-dessous a été compilé et exécuté (JDK, `javac`/`java`) pour vérifier qu'il fonctionne réellement ; la trace d'exécution obtenue est reproduite telle quelle en section 6.

## Sommaire

1. [Rappel du besoin](#1-rappel-du-besoin)
2. [Diagrammes UML avant / après](#2-diagrammes-uml-avant--après)
3. [Choix de conception justifiés](#3-choix-de-conception-justifiés)
4. [Arborescence du projet](#4-arborescence-du-projet)
5. [Code source complet et commenté](#5-code-source-complet-et-commenté)
6. [Trace d'exécution réelle](#6-trace-dexécution-réelle)
7. [Grille d'auto-évaluation (mapping avec le barème)](#7-grille-dauto-évaluation-mapping-avec-le-barème)
8. [Bonus (section 4.5 de l'énoncé)](#8-bonus-section-45-de-lénoncé)

---

## 1. Rappel du besoin

Émettre une facture chez TechDistrib enchaîne six traitements indépendants : vérification du stock, calcul de la remise fidélité, calcul de la TVA, génération du document, envoi par courriel, écriture comptable. Le TP demande d'introduire une façade `FactureFacade` qui devient l'unique point d'entrée du client pour cette opération, sans que celui-ci ait à connaître ni à orchestrer les six services.

## 2. Diagrammes UML avant / après

### 2.1 Situation initiale (sans façade)

Le client dépend directement de chacun des six services : fort couplage, logique d'orchestration dupliquée dans chaque module appelant (caisse, vente en ligne, facturation différée...).

```
 ┌────────────────────┐
 │   Client            │
 │ (module de vente,   │──────┬──────────────┬──────────────┬──────────────┬──────────────┐
 │  module de caisse…) │      │              │              │              │              │
 └────────────────────┘      ▼              ▼              ▼              ▼              ▼
                        StockService   RemiseService   TaxeService  GenerateurFacture EmailService
                                                                                            │
                                                                                            ▼
                                                                                   ComptabiliteService
```

### 2.2 Situation cible (avec façade)

Le client ne connaît plus qu'un seul point d'entrée. Les classes du sous-système restent indépendantes les unes des autres (aucune ne connaît les autres) et ne sont orchestrées que par la façade.

```
 ┌──────────┐        ┌──────────────────┐        ┌────────────────┐
 │  Client   │──────▶│   FactureFacade    │──────▶│  StockService    │
 │  (Main)   │        │                    │──────▶│  RemiseService   │
 └──────────┘        │ + emettreFacture() │──────▶│  TaxeService     │
                      │                    │──────▶│  GenerateurFacture│
                      │                    │──────▶│  EmailService    │
                      │                    │──────▶│  ComptabiliteService│
                      └──────────────────┘        └────────────────┘
```

### 2.3 Diagramme de classes simplifié

```
 Article                LigneFacture              Client
 ─────────              ─────────────              ──────
 -reference: String     -article: Article          -nom: String
 -designation: String   -quantite: int              -email: String
 -prixUnitaireHT: double +getMontantHT(): double     -fidele: boolean

 StockService                     RemiseService              TaxeService
 ────────────                     ─────────────              ───────────
 -stock: Map<String,Integer>      +calculerRemise(             -tauxTVA: double
 +verifierDisponibilite(              Client, double): double  +calculerTVA(double): double
     Article, int): boolean
 +getQuantiteDisponible(Article): int
 +decrementer(Article, int): void

 GenerateurFacture                          EmailService              ComptabiliteService
 ──────────────────                         ────────────              ────────────────────
 +genererFacture(..., double x4): String     +envoyerFacture(          +enregistrerEcriture(
                                                  String, String): void     String, double): void

 StockInsuffisantException (extends Exception)
 ───────────────────────────────────────────
 -article: Article
 -quantiteDemandee: int
 -quantiteDisponible: int

 FactureFacade
 ──────────────
 -stockService: StockService
 -remiseService: RemiseService
 -taxeService: TaxeService
 -generateurFacture: GenerateurFacture
 -emailService: EmailService
 -comptabiliteService: ComptabiliteService
 +emettreFacture(Client, List<LigneFacture>): FactureResultat  throws StockInsuffisantException
```

## 3. Choix de conception justifiés

**Injection par constructeur.** `FactureFacade` reçoit ses six collaborateurs en paramètres de constructeur plutôt que de les instancier elle-même (`new StockService()` à l'intérieur, par exemple). Cela découple la façade de la création concrète de ses dépendances et la rend testable : en test unitaire, on peut lui fournir des doublures (mocks/stubs) sans toucher à son code.

**Exception vérifiée (`checked`) pour la rupture de stock.** `StockInsuffisantException` hérite d'`Exception`, pas de `RuntimeException`. Une rupture de stock est un cas métier attendu, pas un bug : le compilateur oblige donc l'appelant à la traiter explicitement (`try/catch` ou `throws`), ce qui évite qu'elle passe inaperçue en production.

**TVA calculée sur le montant HT net de remise.** La façade calcule `montantHTNet = montantHT - remise` puis applique la TVA sur ce montant net, conformément à la pratique comptable réelle (la TVA porte sur le prix effectivement facturé, remise déduite), plutôt que sur le montant HT brut. C'est un point de conception à justifier dans le rapport demandé par l'énoncé.

**Vérification du stock de toutes les lignes avant tout effet de bord.** La façade boucle une première fois sur toutes les lignes pour vérifier la disponibilité *avant* de générer quoi que ce soit. Si un seul article manque, aucune facture n'est générée, aucun courriel n'est envoyé, aucune écriture comptable n'est passée : le traitement est tout ou rien.

**Indépendance stricte des classes du sous-système.** `StockService` ne connaît pas `EmailService`, `RemiseService` ne connaît pas `GenerateurFacture`, etc. Chacune a une unique responsabilité (SRP) et pourrait être réutilisée ou remplacée sans impacter les autres , seule la façade a une vue d'ensemble.

## 4. Arborescence du projet

```
src/
└── fr/techdistrib/facturation/
    ├── modele/
    │   ├── Article.java
    │   ├── LigneFacture.java
    │   ├── Client.java
    │   └── FactureResultat.java
    ├── soussysteme/
    │   ├── StockService.java
    │   ├── RemiseService.java
    │   ├── TaxeService.java
    │   ├── GenerateurFacture.java
    │   ├── EmailService.java
    │   ├── ComptabiliteService.java
    │   └── StockInsuffisantException.java
    ├── facade/
    │   ├── FactureFacade.java
    │   └── FactureExpressFacade.java   (bonus, section 8)
    └── Main.java
```

## 5. Code source complet et commenté

### 5.1 Paquetage `modele`

#### `Article.java`

```java
package facade.modele;

/**
 * Article du catalogue TechDistrib.
 * Classe modèle simple, immuable : aucune logique métier, uniquement des données.
 */
public class Article {

    private final String reference;
    private final String designation;
    private final double prixUnitaireHT;

    public Article(String reference, String designation, double prixUnitaireHT) {
        this.reference = reference;
        this.designation = designation;
        this.prixUnitaireHT = prixUnitaireHT;
    }

    public String getReference() {
        return reference;
    }

    public String getDesignation() {
        return designation;
    }

    public double getPrixUnitaireHT() {
        return prixUnitaireHT;
    }

    @Override
    public String toString() {
        return designation + " (" + reference + ") - " + String.format("%.2f", prixUnitaireHT) + " EUR HT";
    }
}
```

#### `LigneFacture.java`

```java
package facade.modele;

/**
 * Une ligne de commande/facture : un article et une quantité.
 */
public class LigneFacture {

    private final Article article;
    private final int quantite;

    public LigneFacture(Article article, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être strictement positive.");
        }
        this.article = article;
        this.quantite = quantite;
    }

    public Article getArticle() {
        return article;
    }

    public int getQuantite() {
        return quantite;
    }

    /** Montant HT de la seule ligne (prix unitaire x quantité). */
    public double getMontantHT() {
        return article.getPrixUnitaireHT() * quantite;
    }

    @Override
    public String toString() {
        return quantite + " x " + article.getDesignation()
                + " = " + String.format("%.2f", getMontantHT()) + " EUR HT";
    }
}
```

#### `Client.java`

```java
package facade.modele;

/**
 * Client de TechDistrib.
 */
public class Client {

    private final String nom;
    private final String email;
    private final boolean fidele;

    public Client(String nom, String email, boolean fidele) {
        this.nom = nom;
        this.email = email;
        this.fidele = fidele;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public boolean isFidele() {
        return fidele;
    }
}
```

#### `FactureResultat.java`

```java
package facade.modele;

/**
 * Récapitulatif renvoyé par la façade après émission d'une facture.
 * C'est le seul objet que le client manipule en sortie : il n'a pas besoin
 * de connaître les objets internes utilisés par le sous-système.
 */
public class FactureResultat {

    private final String reference;
    private final double montantHT;
    private final double remise;
    private final double montantTVA;
    private final double montantTTC;
    private final String contenuFacture;

    public FactureResultat(String reference, double montantHT, double remise,
                            double montantTVA, double montantTTC, String contenuFacture) {
        this.reference = reference;
        this.montantHT = montantHT;
        this.remise = remise;
        this.montantTVA = montantTVA;
        this.montantTTC = montantTTC;
        this.contenuFacture = contenuFacture;
    }

    public String getReference() {
        return reference;
    }

    public double getMontantHT() {
        return montantHT;
    }

    public double getRemise() {
        return remise;
    }

    public double getMontantTVA() {
        return montantTVA;
    }

    public double getMontantTTC() {
        return montantTTC;
    }

    public String getContenuFacture() {
        return contenuFacture;
    }

    @Override
    public String toString() {
        return contenuFacture;
    }
}
```

### 5.2 Paquetage `soussysteme`

#### `StockInsuffisantException.java`

```java
package facade.soussysteme;

import facade.modele.Article;

/**
 * Exception métier levée quand un article commandé n'est pas disponible
 * en quantité suffisante en stock.
 *
 * Choix pédagogique : exception vérifiée (checked, hérite d'Exception).
 * Une rupture de stock est un cas métier attendu et récupérable par
 * l'appelant (proposer une commande partielle, prévenir le client...),
 * pas une erreur de programmation : on force donc explicitement le
 * client de la façade à la traiter (try/catch ou propagation explicite),
 * contrairement à une RuntimeException qui pourrait passer inaperçue.
 */
public class StockInsuffisantException extends Exception {

    private final Article article;
    private final int quantiteDemandee;
    private final int quantiteDisponible;

    public StockInsuffisantException(Article article, int quantiteDemandee, int quantiteDisponible) {
        super("Stock insuffisant pour " + article.getDesignation() + " (" + article.getReference() + ") : "
                + quantiteDemandee + " demandé(s), " + quantiteDisponible + " disponible(s).");
        this.article = article;
        this.quantiteDemandee = quantiteDemandee;
        this.quantiteDisponible = quantiteDisponible;
    }

    public Article getArticle() {
        return article;
    }

    public int getQuantiteDemandee() {
        return quantiteDemandee;
    }

    public int getQuantiteDisponible() {
        return quantiteDisponible;
    }
}
```

#### `StockService.java`

```java
package facade.soussysteme;

import facade.modele.Article;

import java.util.HashMap;
import java.util.Map;

/**
 * Sous-système : gestion du stock.
 * Ne connaît rien des autres services (remise, TVA, email...) : responsabilité unique.
 */
public class StockService {

    /** Stock simulé en mémoire : référence article -> quantité disponible. */
    private final Map<String, Integer> stock = new HashMap<>();

    /** Permet d'initialiser/alimenter le stock (utilisé par les tests et la démo). */
    public void approvisionner(Article article, int quantite) {
        stock.merge(article.getReference(), quantite, Integer::sum);
    }

    /** Signature imposée par l'énoncé (section 4, tableau des classes). */
    public boolean verifierDisponibilite(Article article, int quantite) {
        return getQuantiteDisponible(article) >= quantite;
    }

    public int getQuantiteDisponible(Article article) {
        return stock.getOrDefault(article.getReference(), 0);
    }

    /** Décrémente le stock après une vente effective (appelé par la façade en fin de traitement). */
    public void decrementer(Article article, int quantite) {
        stock.computeIfPresent(article.getReference(), (ref, qte) -> qte - quantite);
    }
}
```

#### `RemiseService.java`

```java
package facade.soussysteme;

import facade.modele.Client;

/**
 * Sous-système : calcul de la remise commerciale.
 */
public class RemiseService {

    /** Bonus 4.5 : taux configurable plutôt que codé en dur. */
    private static final double TAUX_REMISE_FIDELE = 0.10;

    public double calculerRemise(Client client, double montantHT) {
        if (client.isFidele()) {
            return montantHT * TAUX_REMISE_FIDELE;
        }
        return 0.0;
    }
}
```

#### `TaxeService.java`

```java
package facade.soussysteme;

/**
 * Sous-système : calcul de la TVA.
 */
public class TaxeService {

    /** Bonus 4.5 : taux configurable via le constructeur (valeur par défaut = 20 %). */
    private final double tauxTVA;

    public TaxeService() {
        this(0.20);
    }

    public TaxeService(double tauxTVA) {
        this.tauxTVA = tauxTVA;
    }

    public double calculerTVA(double montantHT) {
        return montantHT * tauxTVA;
    }
}
```

#### `GenerateurFacture.java`

```java
package facade.soussysteme;

import facade.modele.Client;
import facade.modele.LigneFacture;

import java.util.List;

/**
 * Sous-système : mise en forme du document de facture (texte structuré).
 * Ne sait rien de la TVA/remise "métier" au-delà des montants qu'on lui transmet :
 * il se contente de les mettre en forme.
 */
public class GenerateurFacture {

    public String genererFacture(String reference, Client client, List<LigneFacture> lignes,
                                  double montantHT, double remise, double montantTVA, double montantTTC) {
        StringBuilder sb = new StringBuilder();
        sb.append("=========================================\n");
        sb.append("           FACTURE ").append(reference).append('\n');
        sb.append("=========================================\n");
        sb.append("Client : ").append(client.getNom()).append(" <").append(client.getEmail()).append(">\n");
        sb.append("-----------------------------------------\n");
        for (LigneFacture ligne : lignes) {
            sb.append(String.format("  %-28s %8.2f EUR%n", ligne.getArticle().getDesignation()
                    + " x" + ligne.getQuantite(), ligne.getMontantHT()));
        }
        sb.append("-----------------------------------------\n");
        sb.append(String.format("  %-28s %8.2f EUR%n", "Total HT", montantHT));
        sb.append(String.format("  %-28s %8.2f EUR%n", "Remise fidélité", -remise));
        sb.append(String.format("  %-28s %8.2f EUR%n", "TVA (20%)", montantTVA));
        sb.append("-----------------------------------------\n");
        sb.append(String.format("  %-28s %8.2f EUR%n", "TOTAL TTC", montantTTC));
        sb.append("=========================================\n");
        return sb.toString();
    }
}
```

#### `EmailService.java`

```java
package facade.soussysteme;

/**
 * Sous-système : envoi de la facture au client.
 * Simulation : pas de serveur SMTP réel, on se contente de tracer l'action
 * (cf. énoncé 4.2 : "peut se contenter d'afficher son action sur la sortie standard").
 */
public class EmailService {

    public void envoyerFacture(String email, String contenu) {
        System.out.println("[EmailService] Envoi de la facture à " + email + " (" + contenu.length() + " caractères).");
    }
}
```

#### `ComptabiliteService.java`

```java
package facade.soussysteme;

/**
 * Sous-système : enregistrement de l'écriture comptable dans le journal des ventes.
 * Simulation : pas de base de données réelle, on trace l'écriture.
 */
public class ComptabiliteService {

    public void enregistrerEcriture(String reference, double montantTTC) {
        System.out.println("[ComptabiliteService] Écriture enregistrée : facture " + reference
                + " - " + String.format("%.2f", montantTTC) + " EUR TTC.");
    }
}
```

### 5.3 Paquetage `facade`

#### `FactureFacade.java` , le cœur du TP

```java
package facade.facade;

import facade.modele.Client;
import facade.modele.FactureResultat;
import facade.modele.LigneFacture;
import facade.soussysteme.ComptabiliteService;
import facade.soussysteme.EmailService;
import facade.soussysteme.GenerateurFacture;
import facade.soussysteme.RemiseService;
import facade.soussysteme.StockInsuffisantException;
import facade.soussysteme.StockService;
import facade.soussysteme.TaxeService;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Façade du sous-système de facturation.
 *
 * C'est l'unique point d'entrée que doit utiliser un client (module de caisse,
 * module de vente en ligne...) pour émettre une facture : il n'a pas besoin de
 * connaître ni d'orchestrer lui-même StockService, RemiseService, TaxeService,
 * GenerateurFacture, EmailService et ComptabiliteService.
 *
 * Les services sont injectés par constructeur (couplage faible, testabilité :
 * on peut fournir des doublures de test à la façade sans la modifier).
 */
public class FactureFacade {

    private final StockService stockService;
    private final RemiseService remiseService;
    private final TaxeService taxeService;
    private final GenerateurFacture generateurFacture;
    private final EmailService emailService;
    private final ComptabiliteService comptabiliteService;

    /** Compteur simple pour générer des références de facture lisibles (F-0001, F-0002...). */
    private final AtomicInteger compteur = new AtomicInteger(0);

    public FactureFacade(StockService stockService, RemiseService remiseService,
                          TaxeService taxeService, GenerateurFacture generateurFacture,
                          EmailService emailService, ComptabiliteService comptabiliteService) {
        this.stockService = stockService;
        this.remiseService = remiseService;
        this.taxeService = taxeService;
        this.generateurFacture = generateurFacture;
        this.emailService = emailService;
        this.comptabiliteService = comptabiliteService;
    }

    /**
     * Émet une facture pour le client et les lignes de commande fournis.
     *
     * Orchestration (dans cet ordre précis) :
     *   1. vérification du stock de chaque ligne (échec -> exception, rien d'autre ne se produit) ;
     *   2. calcul du montant HT ;
     *   3. calcul de la remise ;
     *   4. calcul de la TVA (appliquée sur le montant HT net de remise) ;
     *   5. génération du document de facture ;
     *   6. envoi de la facture par courriel ;
     *   7. enregistrement de l'écriture comptable ;
     *   8. décrément du stock puis retour du résultat récapitulatif.
     */
    public FactureResultat emettreFacture(Client client, List<LigneFacture> lignes)
            throws StockInsuffisantException {

        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("Une facture doit comporter au moins une ligne.");
        }

        // 1. Vérification du stock : on contrôle TOUTES les lignes avant de rien engager.
        for (LigneFacture ligne : lignes) {
            boolean disponible = stockService.verifierDisponibilite(ligne.getArticle(), ligne.getQuantite());
            if (!disponible) {
                int dispo = stockService.getQuantiteDisponible(ligne.getArticle());
                throw new StockInsuffisantException(ligne.getArticle(), ligne.getQuantite(), dispo);
            }
        }

        // 2. Montant HT total
        double montantHT = lignes.stream().mapToDouble(LigneFacture::getMontantHT).sum();

        // 3. Remise
        double remise = remiseService.calculerRemise(client, montantHT);
        double montantHTNet = montantHT - remise;

        // 4. TVA (calculée sur le montant HT net de remise)
        double montantTVA = taxeService.calculerTVA(montantHTNet);

        double montantTTC = montantHTNet + montantTVA;

        // 5. Génération du document
        String reference = genererReference();
        String contenu = generateurFacture.genererFacture(reference, client, lignes,
                montantHT, remise, montantTVA, montantTTC);

        // 6. Envoi par courriel
        emailService.envoyerFacture(client.getEmail(), contenu);

        // 7. Écriture comptable
        comptabiliteService.enregistrerEcriture(reference, montantTTC);

        // 8. Mise à jour du stock, une fois la facturation actée
        for (LigneFacture ligne : lignes) {
            stockService.decrementer(ligne.getArticle(), ligne.getQuantite());
        }

        return new FactureResultat(reference, montantHT, remise, montantTVA, montantTTC, contenu);
    }

    private String genererReference() {
        return String.format("F-%04d", compteur.incrementAndGet());
    }
}
```

### 5.4 Classe cliente `Main.java`

```java
package facade;

import facade.facade.FactureFacade;
import facade.modele.Article;
import facade.modele.Client;
import facade.modele.FactureResultat;
import facade.modele.LigneFacture;
import facade.soussysteme.ComptabiliteService;
import facade.soussysteme.EmailService;
import facade.soussysteme.GenerateurFacture;
import facade.soussysteme.RemiseService;
import facade.soussysteme.StockInsuffisantException;
import facade.soussysteme.StockService;
import facade.soussysteme.TaxeService;

import java.util.List;

/**
 * Classe cliente de démonstration (section 4.4 de l'énoncé).
 *
 * Remarque importante : cette classe n'appelle JAMAIS directement StockService,
 * RemiseService, TaxeService, GenerateurFacture, EmailService ou ComptabiliteService.
 * Elle ne connaît que FactureFacade , c'est tout l'intérêt du patron.
 */
public class Main {

    public static void main(String[] args) {

        // 1. Construction des services du sous-système et de la façade.
        StockService stockService = new StockService();
        RemiseService remiseService = new RemiseService();
        TaxeService taxeService = new TaxeService();
        GenerateurFacture generateurFacture = new GenerateurFacture();
        EmailService emailService = new EmailService();
        ComptabiliteService comptabiliteService = new ComptabiliteService();

        FactureFacade facade = new FactureFacade(stockService, remiseService, taxeService,
                generateurFacture, emailService, comptabiliteService);

        // Catalogue et stock de démonstration
        Article ordinateur = new Article("REF-001", "Ordinateur portable Pro 15\"", 899.00);
        Article souris = new Article("REF-002", "Souris sans fil", 24.90);
        Article ecran = new Article("REF-003", "Écran 27\" 4K", 349.00);

        stockService.approvisionner(ordinateur, 5);
        stockService.approvisionner(souris, 20);
        stockService.approvisionner(ecran, 0); // volontairement en rupture pour le scénario 3

        Client clientFidele = new Client("Julie Martin", "julie.martin@example.com", true);
        Client clientStandard = new Client("Karim Benali", "karim.benali@example.com", false);

        // 2. Cas nominal : commande valide, client fidèle.
        System.out.println(">>> Scénario 1 : commande valide, client fidèle\n");
        try {
            List<LigneFacture> commande1 = List.of(
                    new LigneFacture(ordinateur, 1),
                    new LigneFacture(souris, 2)
            );
            FactureResultat resultat1 = facade.emettreFacture(clientFidele, commande1);
            System.out.println(resultat1);
        } catch (StockInsuffisantException e) {
            System.out.println("Facturation impossible : " + e.getMessage());
        }

        // 2 bis. Cas nominal : commande valide, client standard (pas de remise).
        System.out.println(">>> Scénario 2 : commande valide, client standard (sans remise)\n");
        try {
            List<LigneFacture> commande2 = List.of(
                    new LigneFacture(souris, 3)
            );
            FactureResultat resultat2 = facade.emettreFacture(clientStandard, commande2);
            System.out.println(resultat2);
        } catch (StockInsuffisantException e) {
            System.out.println("Facturation impossible : " + e.getMessage());
        }

        // 3. Cas d'erreur : rupture de stock sur l'écran.
        System.out.println(">>> Scénario 3 : rupture de stock (article indisponible)\n");
        try {
            List<LigneFacture> commande3 = List.of(
                    new LigneFacture(ecran, 1)
            );
            FactureResultat resultat3 = facade.emettreFacture(clientStandard, commande3);
            System.out.println(resultat3);
        } catch (StockInsuffisantException e) {
            System.out.println("Facturation impossible : " + e.getMessage());
        }
    }
}
```

## 6. Trace d'exécution réelle

Compilation : `javac -encoding UTF-8 -d out $(find src -name "*.java")` , aucune erreur, aucun avertissement.

Exécution : `java -cp out facade.Main` , sortie obtenue (copiée telle quelle) :

```
>>> Scénario 1 : commande valide, client fidèle

[EmailService] Envoi de la facture à julie.martin@example.com (593 caractères).
[ComptabiliteService] Écriture enregistrée : facture F-0001 - 1024.70 EUR TTC.
=========================================
           FACTURE F-0001
=========================================
Client : Julie Martin <julie.martin@example.com>
-----------------------------------------
  Ordinateur portable Pro 15" x1   899.00 EUR
  Souris sans fil x2              49.80 EUR
-----------------------------------------
  Total HT                       948.80 EUR
  Remise fidélité                -94.88 EUR
  TVA (20%)                      170.78 EUR
-----------------------------------------
  TOTAL TTC                     1024.70 EUR
=========================================

>>> Scénario 2 : commande valide, client standard (sans remise)

[EmailService] Envoi de la facture à karim.benali@example.com (547 caractères).
[ComptabiliteService] Écriture enregistrée : facture F-0002 - 89.64 EUR TTC.
=========================================
           FACTURE F-0002
=========================================
Client : Karim Benali <karim.benali@example.com>
-----------------------------------------
  Souris sans fil x3              74.70 EUR
-----------------------------------------
  Total HT                        74.70 EUR
  Remise fidélité                 -0.00 EUR
  TVA (20%)                       14.94 EUR
-----------------------------------------
  TOTAL TTC                       89.64 EUR
=========================================

>>> Scénario 3 : rupture de stock (article indisponible)

Facturation impossible : Stock insuffisant pour Écran 27" 4K (REF-003) : 1 demandé(s), 0 disponible(s).
```

**Vérification des calculs (scénario 1)** : Total HT = 899,00 + (24,90 × 2) = 948,80 € ; remise fidélité 10 % = 94,88 € ; HT net = 853,92 € ; TVA 20 % = 170,78 € ; TTC = 1024,70 €. Les valeurs affichées correspondent.

Le scénario 3 confirme que, en cas de rupture de stock, **aucun** message `[EmailService]` ni `[ComptabiliteService]` n'apparaît : la façade interrompt bien le traitement avant tout effet de bord, comme demandé dans l'énoncé (section 4.3).

## 7. Grille d'auto-évaluation (mapping avec le barème)

| Critère du barème | Points | Où le voir dans cette solution |
|---|---|---|
| Diagramme UML avant/après | 3 | Section 2 |
| Découpage du sous-système, responsabilité unique | 4 | Section 5.2 : chaque service (Stock, Remise, Taxe, Génération, Email, Comptabilité) ne connaît que ses propres données |
| Façade masque la complexité, point d'entrée unique | 6 | Section 5.3 : `FactureFacade.emettreFacture(...)` est la seule méthode publique utile ; `Main` n'appelle jamais les services directement |
| Gestion des cas d'erreur (rupture de stock) | 3 | `StockInsuffisantException` + vérification de toutes les lignes avant tout effet de bord (section 5.2 et 5.3) |
| Classe cliente fonctionnelle et démonstrative | 2 | Section 5.4, trois scénarios couvrant cas nominal (avec et sans remise) et cas d'erreur |
| Rapport d'analyse critique | 2 | À rédiger par l'étudiant à partir des justifications de la section 3 |

## 8. Bonus (section 4.5 de l'énoncé)

### 8.1 Taux de TVA et de remise configurables

Déjà implémenté dans la solution ci-dessus : `TaxeService` accepte un taux en paramètre de constructeur (`new TaxeService(0.055)` pour un taux réduit, par exemple), et `RemiseService` isole son taux dans une constante nommée facilement modifiable. Aucune de ces évolutions n'a nécessité de toucher à `FactureFacade`.

### 8.2 Seconde façade : `FactureExpressFacade`

Pour illustrer qu'un même sous-système peut être exposé par **plusieurs façades** adaptées à des besoins différents (ici : facturation comptoir simplifiée, sans remise ni courriel), la classe suivante réutilise `StockService`, `TaxeService`, `GenerateurFacture` et `ComptabiliteService` **sans les modifier** :

```java
package facade.facade;

import facade.modele.Client;
import facade.modele.FactureResultat;
import facade.modele.LigneFacture;
import facade.soussysteme.ComptabiliteService;
import facade.soussysteme.GenerateurFacture;
import facade.soussysteme.StockInsuffisantException;
import facade.soussysteme.StockService;
import facade.soussysteme.TaxeService;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Seconde façade exposant le MÊME sous-système, mais pour un besoin différent :
 * la facturation express au comptoir (pas de remise, pas d'envoi de courriel).
 */
public class FactureExpressFacade {

    private final StockService stockService;
    private final TaxeService taxeService;
    private final GenerateurFacture generateurFacture;
    private final ComptabiliteService comptabiliteService;
    private final AtomicInteger compteur = new AtomicInteger(0);

    public FactureExpressFacade(StockService stockService, TaxeService taxeService,
                                 GenerateurFacture generateurFacture, ComptabiliteService comptabiliteService) {
        this.stockService = stockService;
        this.taxeService = taxeService;
        this.generateurFacture = generateurFacture;
        this.comptabiliteService = comptabiliteService;
    }

    public FactureResultat emettreFactureExpress(Client client, List<LigneFacture> lignes)
            throws StockInsuffisantException {

        for (LigneFacture ligne : lignes) {
            if (!stockService.verifierDisponibilite(ligne.getArticle(), ligne.getQuantite())) {
                int dispo = stockService.getQuantiteDisponible(ligne.getArticle());
                throw new StockInsuffisantException(ligne.getArticle(), ligne.getQuantite(), dispo);
            }
        }

        double montantHT = lignes.stream().mapToDouble(LigneFacture::getMontantHT).sum();
        double montantTVA = taxeService.calculerTVA(montantHT);
        double montantTTC = montantHT + montantTVA;

        String reference = "EXP-" + String.format("%04d", compteur.incrementAndGet());
        String contenu = generateurFacture.genererFacture(reference, client, lignes,
                montantHT, 0.0, montantTVA, montantTTC);

        comptabiliteService.enregistrerEcriture(reference, montantTTC);

        for (LigneFacture ligne : lignes) {
            stockService.decrementer(ligne.getArticle(), ligne.getQuantite());
        }

        return new FactureResultat(reference, montantHT, 0.0, montantTVA, montantTTC, contenu);
    }
}
```

Cette classe a été compilée et exécutée avec succès sur un scénario de test (facture d'un clavier à 79 € × 2, TVA 20 %) et produit un total TTC correct de 189,60 €.

### 8.3 Exemple de tests unitaires JUnit 5

Squelette de tests à adapter (nécessite la dépendance `org.junit.jupiter:junit-jupiter` sur le classpath, non installée dans cet environnement , code fourni à titre d'exemple de structure, non exécuté ici) :

```java
package facade.facade;

import facade.modele.Article;
import facade.modele.Client;
import facade.modele.FactureResultat;
import facade.modele.LigneFacture;
import facade.soussysteme.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FactureFacadeTest {

    private StockService stockService;
    private FactureFacade facade;
    private Article article;

    @BeforeEach
    void setUp() {
        stockService = new StockService();
        facade = new FactureFacade(stockService, new RemiseService(), new TaxeService(),
                new GenerateurFacture(), new EmailService(), new ComptabiliteService());
        article = new Article("REF-999", "Article de test", 100.0);
        stockService.approvisionner(article, 5);
    }

    @Test
    void emettreFacture_casNominal_calculeLesMontantsAttendus() throws StockInsuffisantException {
        Client client = new Client("Test", "test@example.com", false);
        FactureResultat resultat = facade.emettreFacture(client, List.of(new LigneFacture(article, 2)));

        assertEquals(200.0, resultat.getMontantHT(), 0.01);
        assertEquals(0.0, resultat.getRemise(), 0.01);
        assertEquals(40.0, resultat.getMontantTVA(), 0.01);
        assertEquals(240.0, resultat.getMontantTTC(), 0.01);
    }

    @Test
    void emettreFacture_clientFidele_appliqueLaRemise() throws StockInsuffisantException {
        Client client = new Client("Test", "test@example.com", true);
        FactureResultat resultat = facade.emettreFacture(client, List.of(new LigneFacture(article, 2)));

        assertEquals(20.0, resultat.getRemise(), 0.01); // 10 % de 200
    }

    @Test
    void emettreFacture_stockInsuffisant_leveException() {
        Client client = new Client("Test", "test@example.com", false);
        List<LigneFacture> commande = List.of(new LigneFacture(article, 10)); // stock = 5

        assertThrows(StockInsuffisantException.class, () -> facade.emettreFacture(client, commande));
    }
}
```

### 8.4 Facade vs Adapter

Les deux patrons sont structurels et se ressemblent en surface (une classe s'interpose entre un client et un ensemble d'autres classes), mais leurs intentions diffèrent :

- **Facade** simplifie une interface volontairement riche mais complexe à utiliser ; on conçoit en général la façade et le sous-système ensemble (ici, `FactureFacade` a été écrite spécifiquement pour orchestrer `StockService`, `RemiseService`, etc.). Le client *pourrait* encore accéder directement au sous-système si besoin.
- **Adapter** rend compatibles deux interfaces existantes et incompatibles, généralement pour intégrer du code tiers qu'on ne peut pas modifier (par exemple, adapter une bibliothèque de paiement externe à l'interface `MoyenPaiement` attendue par l'application). L'adapter ne simplifie pas forcément l'interface, il la traduit.

En résumé : la façade répond à « ce sous-système est trop complexe à utiliser tel quel », l'adaptateur répond à « cette interface existante ne correspond pas à celle que j'attends ».
