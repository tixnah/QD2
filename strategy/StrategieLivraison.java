package strategy;

import java.math.BigDecimal;

interface StrategieLivraison {
    BigDecimal frais(BigDecimal poidsKg, BigDecimal montantHT);
}
