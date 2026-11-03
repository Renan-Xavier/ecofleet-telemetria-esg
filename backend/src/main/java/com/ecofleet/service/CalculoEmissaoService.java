package com.ecofleet.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Serviço responsável pela conversão e inventário de emissões de GEE (Gases de Efeito Estufa)
 * no Escopo 3 (combustão móvel rodoviária), conforme metodologia do Programa Brasileiro GHG Protocol.
 */
@Service
public class CalculoEmissaoService {

    /**
     * Fator de emissão para o Diesel B S-10 rodoviário comercializado no Brasil:
     * 2,671 kg de CO2 equivalente por litro consumido.
     */
    public static final BigDecimal FATOR_EMISSAO_DIESEL_KG = new BigDecimal("2.671");

    public BigDecimal calcularEmissaoKg(BigDecimal litros) {
        if (litros == null || litros.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        return litros.multiply(FATOR_EMISSAO_DIESEL_KG).setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal converterKgParaToneladas(BigDecimal emissaoKg) {
        if (emissaoKg == null || emissaoKg.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        }
        return emissaoKg.divide(BigDecimal.valueOf(1000), 3, RoundingMode.HALF_UP);
    }
}
