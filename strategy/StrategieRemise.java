package strategy;

import java.math.BigDecimal;

interface StrategieRemise {
    BigDecimal appliquer(BigDecimal montantHT);
}
