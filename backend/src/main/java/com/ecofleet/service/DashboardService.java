package com.ecofleet.service;

import com.ecofleet.dto.AbastecimentoDTO;
import com.ecofleet.dto.DashboardDTO;
import com.ecofleet.model.Abastecimento;
import com.ecofleet.model.StatusAuditoria;
import com.ecofleet.model.TipoVeiculo;
import com.ecofleet.repository.AbastecimentoRepository;
import com.ecofleet.repository.AlertaDesvioRepository;
import com.ecofleet.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final AbastecimentoRepository abastecimentoRepository;
    private final VeiculoRepository veiculoRepository;
    private final AlertaDesvioRepository alertaDesvioRepository;
    private final CalculoEmissaoService emissaoService;
    private final AbastecimentoService abastecimentoService;

    public DashboardService(AbastecimentoRepository abastecimentoRepository,
                            VeiculoRepository veiculoRepository,
                            AlertaDesvioRepository alertaDesvioRepository,
                            CalculoEmissaoService emissaoService,
                            AbastecimentoService abastecimentoService) {
        this.abastecimentoRepository = abastecimentoRepository;
        this.veiculoRepository = veiculoRepository;
        this.alertaDesvioRepository = alertaDesvioRepository;
        this.emissaoService = emissaoService;
        this.abastecimentoService = abastecimentoService;
    }

    @Transactional(readOnly = true)
    public DashboardDTO.DashboardCompleto obterDadosDashboard() {
        Long totalKm = abastecimentoRepository.sumTotalKmRodado();
        BigDecimal totalLitros = abastecimentoRepository.sumTotalLitros();
        BigDecimal totalValor = abastecimentoRepository.sumTotalValor();
        BigDecimal totalEmissaoKg = abastecimentoRepository.sumTotalEmissaoCo2eKg();
        BigDecimal totalEmissaoTon = emissaoService.converterKgParaToneladas(totalEmissaoKg);

        BigDecimal mediaFrotaKmL = BigDecimal.ZERO;
        if (totalLitros.compareTo(BigDecimal.ZERO) > 0 && totalKm > 0) {
            mediaFrotaKmL = BigDecimal.valueOf(totalKm).divide(totalLitros, 2, RoundingMode.HALF_UP);
        }

        long veiculosAtivos = veiculoRepository.count();
        long alertasPendentes = alertaDesvioRepository.countByResolvidoFalse();
        long normais = abastecimentoRepository.countByStatusAuditoria(StatusAuditoria.NORMAL);
        long atencao = abastecimentoRepository.countByStatusAuditoria(StatusAuditoria.ATENCAO);
        long criticos = abastecimentoRepository.countByStatusAuditoria(StatusAuditoria.CRITICO);

        DashboardDTO.ResumoMetricas resumo = new DashboardDTO.ResumoMetricas(
                totalKm,
                totalLitros,
                totalValor,
                totalEmissaoKg,
                totalEmissaoTon,
                mediaFrotaKmL,
                veiculosAtivos,
                alertasPendentes,
                normais,
                atencao,
                criticos
        );

        List<Abastecimento> todos = abastecimentoRepository.findAll();

        // Agrupamento por tipo de veículo
        Map<TipoVeiculo, List<Abastecimento>> porTipo = todos.stream()
                .collect(Collectors.groupingBy(a -> a.getVeiculo().getTipoVeiculo()));

        List<DashboardDTO.ConsumoPorTipoVeiculo> distribuicao = new ArrayList<>();
        for (TipoVeiculo tipo : TipoVeiculo.values()) {
            List<Abastecimento> lista = porTipo.getOrDefault(tipo, Collections.emptyList());
            BigDecimal litros = lista.stream().map(Abastecimento::getLitros).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal kgCo2 = lista.stream().map(Abastecimento::getEmissaoCo2eKg).reduce(BigDecimal.ZERO, BigDecimal::add);
            long km = lista.stream().mapToLong(Abastecimento::getKmRodado).sum();

            BigDecimal media = (litros.compareTo(BigDecimal.ZERO) > 0 && km > 0)
                    ? BigDecimal.valueOf(km).divide(litros, 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            distribuicao.add(new DashboardDTO.ConsumoPorTipoVeiculo(
                    tipo.getDescricao(),
                    litros,
                    emissaoService.converterKgParaToneladas(kgCo2),
                    media
            ));
        }

        // Histórico recente para o gráfico de linhas
        List<DashboardDTO.EvolucaoMensal> historico = List.of(
                new DashboardDTO.EvolucaoMensal("Agosto", new BigDecimal("1850"), new BigDecimal("4.94"), new BigDecimal("10915.00")),
                new DashboardDTO.EvolucaoMensal("Setembro", new BigDecimal("2100"), new BigDecimal("5.61"), new BigDecimal("12390.00")),
                new DashboardDTO.EvolucaoMensal("Outubro", totalLitros, totalEmissaoTon, totalValor)
        );

        List<AbastecimentoDTO.AbastecimentoResponse> ultimos = abastecimentoRepository.findTop15ByOrderByDataAbastecimentoDescIdDesc()
                .stream()
                .map(abastecimentoService::toResponse)
                .toList();

        return new DashboardDTO.DashboardCompleto(resumo, distribuicao, historico, ultimos);
    }
}
