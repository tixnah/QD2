package strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

class RemisePourcentage implements StrategieRemise {
    private final BigDecimal pourcentage;

    RemisePourcentage(String pourcentage) {
        this.pourcentage = new BigDecimal(pourcentage);
    }

    @Override
    public BigDecimal appliquer(BigDecimal montantHT) {
        BigDecimal remise = montantHT.multiply(pourcentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        return montantHT.subtract(remise);
    }
}
