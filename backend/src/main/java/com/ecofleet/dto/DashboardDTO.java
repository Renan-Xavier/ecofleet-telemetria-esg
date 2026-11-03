package com.ecofleet.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardDTO {

    public record ResumoMetricas(
        Long totalKmRodado,
        BigDecimal totalLitrosDiesel,
        BigDecimal totalGastoReais,
        BigDecimal totalEmissoesKgCo2e,
        BigDecimal totalEmissoesToneladasCo2e,
        BigDecimal mediaFrotaKmL,
        long totalVeiculosAtivos,
        long alertasPendentes,
        long abastecimentosNormais,
        long abastecimentosAtencao,
        long abastecimentosCriticos
    ) {}

    public record ConsumoPorTipoVeiculo(
        String tipoVeiculo,
        BigDecimal totalLitros,
        BigDecimal totalEmissoesToneladas,
        BigDecimal consumoMedioKmL
    ) {}

    public record EvolucaoMensal(
        String mes,
        BigDecimal litros,
        BigDecimal emissoesToneladas,
        BigDecimal custoReais
    ) {}

    public record DashboardCompleto(
        ResumoMetricas resumo,
        List<ConsumoPorTipoVeiculo> distribuicaoPorTipo,
        List<EvolucaoMensal> historicoMensal,
        List<AbastecimentoDTO.AbastecimentoResponse> ultimosLancamentos
    ) {}
}
