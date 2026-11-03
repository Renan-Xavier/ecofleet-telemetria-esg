package com.ecofleet.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculoEmissaoServiceTest {

    private CalculoEmissaoService emissaoService;

    @BeforeEach
    void setUp() {
        emissaoService = new CalculoEmissaoService();
    }

    @Test
    @DisplayName("Deve calcular emissão de CO2e em kg corretamente para 100 litros de Diesel S10")
    void deveCalcularEmissaoKgComSucesso() {
        BigDecimal litros = new BigDecimal("100.00");
        // 100 * 2.671 = 267.100 kg
        BigDecimal resultado = emissaoService.calcularEmissaoKg(litros);
        assertEquals(new BigDecimal("267.100"), resultado);
    }

    @Test
    @DisplayName("Deve converter kg de CO2e em toneladas com 3 casas decimais")
    void deveConverterKgParaToneladas() {
        BigDecimal kg = new BigDecimal("2671.000");
        BigDecimal toneladas = emissaoService.converterKgParaToneladas(kg);
        assertEquals(new BigDecimal("2.671"), toneladas);
    }

    @Test
    @DisplayName("Deve retornar zero caso o volume de litros seja nulo ou zero")
    void deveRetornarZeroQuandoLitrosNuloOuZero() {
        assertEquals(new BigDecimal("0.000"), emissaoService.calcularEmissaoKg(null));
        assertEquals(new BigDecimal("0.000"), emissaoService.calcularEmissaoKg(BigDecimal.ZERO));
    }
}
