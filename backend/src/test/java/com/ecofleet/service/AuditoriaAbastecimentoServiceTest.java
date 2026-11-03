package com.ecofleet.service;

import com.ecofleet.exception.ValidacaoException;
import com.ecofleet.model.StatusAuditoria;
import com.ecofleet.model.TipoVeiculo;
import com.ecofleet.model.Veiculo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AuditoriaAbastecimentoServiceTest {

    private AuditoriaAbastecimentoService auditoriaService;
    private Veiculo veiculoCarreta;

    @BeforeEach
    void setUp() {
        auditoriaService = new AuditoriaAbastecimentoService();
        veiculoCarreta = new Veiculo(
                "ABC1D23",
                "Scania R450",
                TipoVeiculo.CARRETA,
                new BigDecimal("900.00"), // Capacidade máx tanque 900L
                new BigDecimal("2.20")    // Meta consumo 2.20 km/l
        );
    }

    @Test
    @DisplayName("Deve lançar ValidacaoException quando volume de litros exceder o tanque do caminhão")
    void deveLancarExcecaoQuandoLitrosExcederTanque() {
        BigDecimal litrosExcessivos = new BigDecimal("950.00");

        ValidacaoException exception = assertThrows(ValidacaoException.class, () ->
                auditoriaService.validarCapacidadeTanque(veiculoCarreta, litrosExcessivos)
        );

        assertTrue(exception.getMessage().contains("Inconsistência de capacidade"));
    }

    @Test
    @DisplayName("Não deve lançar exceção quando o volume estiver dentro da capacidade do tanque")
    void naoDeveLancarExcecaoQuandoVolumeValido() {
        BigDecimal litrosValidos = new BigDecimal("850.00");
        assertDoesNotThrow(() -> auditoriaService.validarCapacidadeTanque(veiculoCarreta, litrosValidos));
    }

    @Test
    @DisplayName("Deve lançar ValidacaoException se o odômetro atual for menor ou igual ao anterior")
    void deveLancarExcecaoQuandoOdometroInconsistente() {
        assertThrows(ValidacaoException.class, () ->
                auditoriaService.calcularKmRodado(1000, 1000)
        );

        assertThrows(ValidacaoException.class, () ->
                auditoriaService.calcularKmRodado(990, 1000)
        );
    }

    @Test
    @DisplayName("Deve calcular corretamente km rodados quando odômetro for válido")
    void deveCalcularKmRodadoCorretamente() {
        int kmRodado = auditoriaService.calcularKmRodado(152400, 151520);
        assertEquals(880, kmRodado);
    }

    @Test
    @DisplayName("Deve calcular consumo médio km/l com precisão de 2 casas decimais")
    void deveCalcularConsumoKmL() {
        int kmRodado = 880;
        BigDecimal litros = new BigDecimal("400.00");
        BigDecimal consumo = auditoriaService.calcularConsumoKmL(kmRodado, litros);
        assertEquals(new BigDecimal("2.20"), consumo);
    }

    @Test
    @DisplayName("Deve classificar status como NORMAL quando rendimento atingir a meta")
    void deveClassificarComoNormal() {
        BigDecimal consumo = new BigDecimal("2.20");
        BigDecimal meta = new BigDecimal("2.20");
        assertEquals(StatusAuditoria.NORMAL, auditoriaService.classificarStatus(consumo, meta));
    }

    @Test
    @DisplayName("Deve classificar status como ATENCAO quando rendimento estiver entre 70% e 85% da meta")
    void deveClassificarComoAtencao() {
        // Meta 2.20 -> 80% = 1.76 km/l
        BigDecimal consumo = new BigDecimal("1.76");
        BigDecimal meta = new BigDecimal("2.20");
        assertEquals(StatusAuditoria.ATENCAO, auditoriaService.classificarStatus(consumo, meta));
    }

    @Test
    @DisplayName("Deve classificar status como CRITICO quando rendimento ficar abaixo de 70% da meta")
    void deveClassificarComoCritico() {
        // Meta 2.20 -> 65% = 1.43 km/l (alerta de desvio / vazamento)
        BigDecimal consumo = new BigDecimal("1.43");
        BigDecimal meta = new BigDecimal("2.20");
        assertEquals(StatusAuditoria.CRITICO, auditoriaService.classificarStatus(consumo, meta));
    }
}
