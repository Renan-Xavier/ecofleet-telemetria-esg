package com.ecofleet.dto;

import com.ecofleet.model.TipoVeiculo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class VeiculoDTO {

    public record VeiculoRequest(
        @NotBlank(message = "A placa é obrigatória")
        @Pattern(regexp = "^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$", message = "Formato de placa inválido (Padrão Mercosul ou Tradicional: ABC1D23 ou ABC1234)")
        String placa,

        @NotBlank(message = "O modelo é obrigatório")
        String modelo,

        @NotNull(message = "O tipo de veículo é obrigatório")
        TipoVeiculo tipoVeiculo,

        @NotNull(message = "A capacidade do tanque é obrigatória")
        @DecimalMin(value = "50.0", message = "A capacidade mínima do tanque é 50 litros")
        BigDecimal capacidadeTanque,

        @NotNull(message = "A meta de consumo km/l é obrigatória")
        @DecimalMin(value = "0.5", message = "A meta de consumo deve ser maior que 0.5 km/l")
        BigDecimal metaConsumoKmL
    ) {}

    public record VeiculoResponse(
        Long id,
        String placa,
        String modelo,
        TipoVeiculo tipoVeiculo,
        String tipoVeiculoDescricao,
        BigDecimal capacidadeTanque,
        BigDecimal metaConsumoKmL,
        Boolean ativo,
        LocalDateTime criadoEm
    ) {}
}
