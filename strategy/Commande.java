package strategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

class Commande {
    private record Ligne(String designation, int quantite, BigDecimal prixHT, BigDecimal poidsKg) {}

    private final List<Ligne> lignes = new ArrayList<>();
    private StrategieRemise remise = new SansRemise();
    private StrategieLivraison livraison = new LivraisonStandard();

    public Commande ajouter(String designation, int qte, String prixHT, String poidsKg) {
        lignes.add(new Ligne(designation, qte, new BigDecimal(prixHT), new BigDecimal(poidsKg)));
        return this;
    }

    // Les stratégies peuvent changer à l'exécution.
    public void setRemise(StrategieRemise remise) {
        this.remise = remise;
    }

    public void setLivraison(StrategieLivraison livraison) {
        this.livraison = livraison;
    }

    private BigDecimal sousTotal() {
        return lignes.stream()
                .map(ligne -> ligne.prixHT().multiply(BigDecimal.valueOf(ligne.quantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal poidsTotal() {
        return lignes.stream()
                .map(ligne -> ligne.poidsKg().multiply(BigDecimal.valueOf(ligne.quantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalHT() {
        BigDecimal apresRemise = remise.appliquer(sousTotal());
        return apresRemise.add(livraison.frais(poidsTotal(), apresRemise));
    }

    public void afficher(String titre) {
        System.out.printf("%-35s -> Total HT : %8.2f EUR%n", titre, totalHT());
    }
}
