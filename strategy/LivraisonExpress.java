package strategy;

import java.math.BigDecimal;

class LivraisonExpress implements StrategieLivraison {
    @Override
    public BigDecimal frais(BigDecimal poidsKg, BigDecimal montantHT) {
        return new BigDecimal("9.90").add(poidsKg.multiply(new BigDecimal("1.50")));
    }
}
