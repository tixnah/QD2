package strategy;

import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Commande commande = new Commande()
                .ajouter("Jetson Orin Nano", 1, "249.00", "0.3")
                .ajouter("Capteur LiDAR", 1, "89.90", "0.5");

        commande.afficher("Standard, sans remise");

        commande.setRemise(new RemisePourcentage("10"));
        commande.afficher("Standard, remise 10 %");

        commande.setRemise(new RemiseSeuil("300", "25"));
        commande.setLivraison(new LivraisonExpress());
        commande.afficher("Express, remise 25 EUR dès 300 EUR");

        commande.setLivraison(new RetraitMagasin());
        commande.afficher("Retrait magasin, remise seuil");

        // Variante avec une stratégie sous forme de lambda.
        commande.setRemise(montantHT -> montantHT.subtract(new BigDecimal("5")));
        commande.afficher("Lambda : remise fixe 5 EUR");
    }
}
