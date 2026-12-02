package strategy;

import java.math.BigDecimal;

class SansRemise implements StrategieRemise {
    @Override
    public BigDecimal appliquer(BigDecimal montantHT) {
        return montantHT;
    }
}
