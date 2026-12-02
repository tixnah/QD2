package strategy;

import java.math.BigDecimal;

class RemiseSeuil implements StrategieRemise {
    private final BigDecimal seuil;
    private final BigDecimal montantRemise;

    RemiseSeuil(String seuil, String montantRemise) {
        this.seuil = new BigDecimal(seuil);
        this.montantRemise = new BigDecimal(montantRemise);
    }

    @Override
    public BigDecimal appliquer(BigDecimal montantHT) {
        return montantHT.compareTo(seuil) >= 0
                ? montantHT.subtract(montantRemise)
                : montantHT;
    }
}
