package com.ecofleet.service;

import com.ecofleet.dto.VeiculoDTO;
import com.ecofleet.exception.RecursoNaoEncontradoException;
import com.ecofleet.exception.ValidacaoException;
import com.ecofleet.model.Veiculo;
import com.ecofleet.repository.VeiculoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;

    public VeiculoService(VeiculoRepository veiculoRepository) {
        this.veiculoRepository = veiculoRepository;
    }

    @Transactional(readOnly = true)
    public List<VeiculoDTO.VeiculoResponse> listarTodos() {
        return veiculoRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VeiculoDTO.VeiculoResponse> listarAtivos() {
        return veiculoRepository.findByAtivoTrueOrderByPlacaAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Veiculo buscarPorId(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veículo não encontrado com o ID: " + id));
    }

    @Transactional
    public VeiculoDTO.VeiculoResponse cadastrar(VeiculoDTO.VeiculoRequest request) {
        String placaFormatada = request.placa().toUpperCase().trim();
        if (veiculoRepository.existsByPlaca(placaFormatada)) {
            throw new ValidacaoException("Já existe um veículo cadastrado com a placa: " + placaFormatada);
        }

        Veiculo veiculo = new Veiculo(
                placaFormatada,
                request.modelo(),
                request.tipoVeiculo(),
                request.capacidadeTanque(),
                request.metaConsumoKmL()
        );

        Veiculo salvo = veiculoRepository.save(veiculo);
        return toResponse(salvo);
    }

    public VeiculoDTO.VeiculoResponse toResponse(Veiculo v) {
        return new VeiculoDTO.VeiculoResponse(
                v.getId(),
                v.getPlaca(),
                v.getModelo(),
                v.getTipoVeiculo(),
                v.getTipoVeiculo().getDescricao(),
                v.getCapacidadeTanque(),
                v.getMetaConsumoKmL(),
                v.getAtivo(),
                v.getCriadoEm()
        );
    }
}
