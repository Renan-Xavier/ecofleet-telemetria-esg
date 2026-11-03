package com.ecofleet.dto;

import com.ecofleet.model.StatusAuditoria;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AbastecimentoDTO {

    public record AbastecimentoRequest(
        @NotNull(message = "O ID do veículo é obrigatório")
        Long veiculoId,

        @NotNull(message = "A data do abastecimento é obrigatória")
        LocalDate dataAbastecimento,

        @NotNull(message = "O odômetro/km atual é obrigatório")
        @Min(value = 1, message = "O odômetro atual deve ser maior que zero")
        Integer kmAtual,

        @NotNull(message = "O volume em litros é obrigatório")
        @DecimalMin(value = "1.0", message = "O volume mínimo de abastecimento é 1 litro")
        BigDecimal litros,

        @NotNull(message = "O valor total pago é obrigatório")
        @DecimalMin(value = "5.0", message = "O valor total mínimo é R$ 5,00")
        BigDecimal valorTotal,

        @NotBlank(message = "O nome ou rede do posto é obrigatório")
        String posto,

        String tipoCombustivel,
        String observacao
    ) {}

    public record AbastecimentoResponse(
        Long id,
        Long veiculoId,
        String veiculoPlaca,
        String veiculoModelo,
        LocalDate dataAbastecimento,
        Integer kmAtual,
        Integer kmAnterior,
        Integer kmRodado,
        BigDecimal litros,
        BigDecimal valorTotal,
        BigDecimal precoLitro,
        String posto,
        String tipoCombustivel,
        BigDecimal consumoKmL,
        BigDecimal emissaoCo2eKg,
        BigDecimal emissaoCo2eToneladas,
        StatusAuditoria statusAuditoria,
        String statusAuditoriaDescricao,
        String observacao,
        LocalDateTime criadoEm
    ) {}

    public record PreviaAuditoriaResponse(
        Integer kmRodado,
        BigDecimal consumoKmL,
        BigDecimal emissaoCo2eKg,
        StatusAuditoria statusAuditoria,
        String alertaMensagem,
        boolean bloqueadoPorCapacidade
    ) {}
}
