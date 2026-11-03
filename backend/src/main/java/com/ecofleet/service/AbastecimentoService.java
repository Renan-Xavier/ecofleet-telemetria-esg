package com.ecofleet.service;

import com.ecofleet.dto.AbastecimentoDTO;
import com.ecofleet.exception.RecursoNaoEncontradoException;
import com.ecofleet.model.*;
import com.ecofleet.repository.AbastecimentoRepository;
import com.ecofleet.repository.AlertaDesvioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class AbastecimentoService {

    private final AbastecimentoRepository abastecimentoRepository;
    private final AlertaDesvioRepository alertaDesvioRepository;
    private final VeiculoService veiculoService;
    private final AuditoriaAbastecimentoService auditoriaService;
    private final CalculoEmissaoService emissaoService;

    public AbastecimentoService(AbastecimentoRepository abastecimentoRepository,
                                AlertaDesvioRepository alertaDesvioRepository,
                                VeiculoService veiculoService,
                                AuditoriaAbastecimentoService auditoriaService,
                                CalculoEmissaoService emissaoService) {
        this.abastecimentoRepository = abastecimentoRepository;
        this.alertaDesvioRepository = alertaDesvioRepository;
        this.veiculoService = veiculoService;
        this.auditoriaService = auditoriaService;
        this.emissaoService = emissaoService;
    }

    @Transactional(readOnly = true)
    public Page<AbastecimentoDTO.AbastecimentoResponse> listar(Long veiculoId, Pageable pageable) {
        Page<Abastecimento> page = (veiculoId != null)
                ? abastecimentoRepository.findByVeiculoIdOrderByDataAbastecimentoDescIdDesc(veiculoId, pageable)
                : abastecimentoRepository.findAllByOrderByDataAbastecimentoDescIdDesc(pageable);
        return page.map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public AbastecimentoDTO.AbastecimentoResponse buscarPorId(Long id) {
        Abastecimento a = abastecimentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Abastecimento não encontrado: " + id));
        return toResponse(a);
    }

    @Transactional(readOnly = true)
    public AbastecimentoDTO.PreviaAuditoriaResponse calcularPrevia(Long veiculoId, Integer kmAtual, BigDecimal litros) {
        Veiculo veiculo = veiculoService.buscarPorId(veiculoId);
        Optional<Abastecimento> ultimo = abastecimentoRepository.findTopByVeiculoIdOrderByKmAtualDesc(veiculoId);

        boolean bloqueado = litros.compareTo(veiculo.getCapacidadeTanque()) > 0;
        int kmAnterior = ultimo.map(Abastecimento::getKmAtual).orElse(kmAtual);
        int kmRodado = Math.max(0, kmAtual - kmAnterior);

        BigDecimal consumoKmL = auditoriaService.calcularConsumoKmL(kmRodado, litros);
        BigDecimal emissaoKg = emissaoService.calcularEmissaoKg(litros);
        StatusAuditoria status = auditoriaService.classificarStatus(consumoKmL, veiculo.getMetaConsumoKmL());

        String mensagemAlerta = null;
        if (bloqueado) {
            mensagemAlerta = String.format("Atenção: O volume informado (%.1f L) excede o tanque do caminhão (%.1f L).",
                    litros, veiculo.getCapacidadeTanque());
        } else if (status == StatusAuditoria.CRITICO) {
            mensagemAlerta = String.format("Rendimento crítico: %.2f km/l (meta: %.2f km/l).",
                    consumoKmL, veiculo.getMetaConsumoKmL());
        }

        return new AbastecimentoDTO.PreviaAuditoriaResponse(
                kmRodado,
                consumoKmL,
                emissaoKg,
                status,
                mensagemAlerta,
                bloqueado
        );
    }

    @Transactional
    public AbastecimentoDTO.AbastecimentoResponse registrar(AbastecimentoDTO.AbastecimentoRequest request) {
        Veiculo veiculo = veiculoService.buscarPorId(request.veiculoId());

        // 1. Auditoria de capacidade física
        auditoriaService.validarCapacidadeTanque(veiculo, request.litros());

        // 2. Busca último odômetro para apuração de km rodado
        Optional<Abastecimento> ultimo = abastecimentoRepository.findTopByVeiculoIdOrderByKmAtualDesc(veiculo.getId());
        Integer kmAnterior = ultimo.map(Abastecimento::getKmAtual).orElse(request.kmAtual());
        int kmRodado = auditoriaService.calcularKmRodado(request.kmAtual(), kmAnterior);

        // 3. Cálculos de rendimento e emissões
        BigDecimal consumoKmL = auditoriaService.calcularConsumoKmL(kmRodado, request.litros());
        BigDecimal emissaoKg = emissaoService.calcularEmissaoKg(request.litros());
        StatusAuditoria status = auditoriaService.classificarStatus(consumoKmL, veiculo.getMetaConsumoKmL());

        BigDecimal precoLitro = request.valorTotal().divide(request.litros(), 3, RoundingMode.HALF_UP);

        // 4. Montagem da entidade
        Abastecimento a = new Abastecimento();
        a.setVeiculo(veiculo);
        a.setDataAbastecimento(request.dataAbastecimento());
        a.setKmAtual(request.kmAtual());
        a.setKmAnterior(kmAnterior);
        a.setKmRodado(kmRodado);
        a.setLitros(request.litros());
        a.setValorTotal(request.valorTotal());
        a.setPrecoLitro(precoLitro);
        a.setPosto(request.posto().trim());
        a.setTipoCombustivel(request.tipoCombustivel() != null ? request.tipoCombustivel() : "DIESEL_S10");
        a.setConsumoKmL(consumoKmL);
        a.setEmissaoCo2eKg(emissaoKg);
        a.setStatusAuditoria(status);
        a.setObservacao(request.observacao());

        Abastecimento salvo = abastecimentoRepository.save(a);

        // 5. Gera alerta se houver anomalia crítica
        if (status == StatusAuditoria.CRITICO) {
            String descricaoAlerta = String.format(
                    "Veículo %s: consumo registrado de %.2f km/l está severamente abaixo da meta de %.2f km/l.",
                    veiculo.getPlaca(), consumoKmL, veiculo.getMetaConsumoKmL()
            );
            AlertaDesvio alerta = new AlertaDesvio(salvo, TipoAlerta.CONSUMO_ANOMALO, descricaoAlerta);
            alertaDesvioRepository.save(alerta);
        }

        return toResponse(salvo);
    }

    public AbastecimentoDTO.AbastecimentoResponse toResponse(Abastecimento a) {
        BigDecimal toneladas = emissaoService.converterKgParaToneladas(a.getEmissaoCo2eKg());
        return new AbastecimentoDTO.AbastecimentoResponse(
                a.getId(),
                a.getVeiculo().getId(),
                a.getVeiculo().getPlaca(),
                a.getVeiculo().getModelo(),
                a.getDataAbastecimento(),
                a.getKmAtual(),
                a.getKmAnterior(),
                a.getKmRodado(),
                a.getLitros(),
                a.getValorTotal(),
                a.getPrecoLitro(),
                a.getPosto(),
                a.getTipoCombustivel(),
                a.getConsumoKmL(),
                a.getEmissaoCo2eKg(),
                toneladas,
                a.getStatusAuditoria(),
                a.getStatusAuditoria().getDescricao(),
                a.getObservacao(),
                a.getCriadoEm()
        );
    }
}
