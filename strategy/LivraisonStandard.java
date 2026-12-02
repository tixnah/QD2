package strategy;

import java.math.BigDecimal;

class LivraisonStandard implements StrategieLivraison {
    @Override
    public BigDecimal frais(BigDecimal poidsKg, BigDecimal montantHT) {
        return montantHT.compareTo(new BigDecimal("100")) >= 0
                ? BigDecimal.ZERO
                : new BigDecimal("4.90");
    }
}
