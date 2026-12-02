package strategy;

import java.math.BigDecimal;

class RetraitMagasin implements StrategieLivraison {
    @Override
    public BigDecimal frais(BigDecimal poidsKg, BigDecimal montantHT) {
        return BigDecimal.ZERO;
    }
}
