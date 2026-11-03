package com.ecofleet.service;

import com.ecofleet.model.StatusAuditoria;
import com.ecofleet.model.TipoAlerta;
import com.ecofleet.model.Veiculo;
import com.ecofleet.exception.ValidacaoException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Serviço responsável por auditar lançamentos de combustível contra a capacidade física
 * do veículo e contra as metas históricas de rendimento.
 */
@Service
public class AuditoriaAbastecimentoService {

    public void validarCapacidadeTanque(Veiculo veiculo, BigDecimal litros) {
        if (litros.compareTo(veiculo.getCapacidadeTanque()) > 0) {
            throw new ValidacaoException(String.format(
                "Inconsistência de capacidade: volume abastecido (%.2f L) excede o tanque físico do veículo %s (%.2f L).",
                litros, veiculo.getPlaca(), veiculo.getCapacidadeTanque()
            ));
        }
    }

    public int calcularKmRodado(Integer kmAtual, Integer kmAnterior) {
        if (kmAnterior != null && kmAtual <= kmAnterior) {
            throw new ValidacaoException(String.format(
                "Odômetro inconsistente: km atual informado (%d) deve ser maior que o último registro (%d).",
                kmAtual, kmAnterior
            ));
        }
        return (kmAnterior != null) ? (kmAtual - kmAnterior) : 0;
    }

    public BigDecimal calcularConsumoKmL(int kmRodado, BigDecimal litros) {
        if (kmRodado <= 0 || litros == null || litros.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(kmRodado).divide(litros, 2, RoundingMode.HALF_UP);
    }

    public StatusAuditoria classificarStatus(BigDecimal consumoKmL, BigDecimal metaConsumoKmL) {
        if (consumoKmL.compareTo(BigDecimal.ZERO) <= 0 || metaConsumoKmL.compareTo(BigDecimal.ZERO) <= 0) {
            return StatusAuditoria.NORMAL;
        }

        BigDecimal limiteCritico = metaConsumoKmL.multiply(BigDecimal.valueOf(0.70));
        BigDecimal limiteAtencao = metaConsumoKmL.multiply(BigDecimal.valueOf(0.85));

        if (consumoKmL.compareTo(limiteCritico) < 0) {
            return StatusAuditoria.CRITICO;
        } else if (consumoKmL.compareTo(limiteAtencao) < 0) {
            return StatusAuditoria.ATENCAO;
        } else {
            return StatusAuditoria.NORMAL;
        }
    }

    public TipoAlerta determinarTipoAlerta(StatusAuditoria status, BigDecimal litros, BigDecimal capacidadeTanque) {
        if (litros.compareTo(capacidadeTanque) > 0) {
            return TipoAlerta.CAPACIDADE_EXCEDIDA;
        }
        if (status == StatusAuditoria.CRITICO) {
            return TipoAlerta.CONSUMO_ANOMALO;
        }
        return null;
    }
}
