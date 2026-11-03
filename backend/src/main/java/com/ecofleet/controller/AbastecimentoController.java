package com.ecofleet.controller;

import com.ecofleet.dto.AbastecimentoDTO;
import com.ecofleet.service.AbastecimentoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/abastecimentos")
public class AbastecimentoController {

    private final AbastecimentoService abastecimentoService;

    public AbastecimentoController(AbastecimentoService abastecimentoService) {
        this.abastecimentoService = abastecimentoService;
    }

    @GetMapping
    public ResponseEntity<Page<AbastecimentoDTO.AbastecimentoResponse>> listar(
            @RequestParam(required = false) Long veiculoId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {
        Pageable pageable = PageRequest.of(pagina, tamanho);
        return ResponseEntity.ok(abastecimentoService.listar(veiculoId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AbastecimentoDTO.AbastecimentoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(abastecimentoService.buscarPorId(id));
    }

    @GetMapping("/previa")
    public ResponseEntity<AbastecimentoDTO.PreviaAuditoriaResponse> previa(
            @RequestParam Long veiculoId,
            @RequestParam Integer kmAtual,
            @RequestParam BigDecimal litros) {
        return ResponseEntity.ok(abastecimentoService.calcularPrevia(veiculoId, kmAtual, litros));
    }

    @PostMapping
    public ResponseEntity<AbastecimentoDTO.AbastecimentoResponse> registrar(
            @RequestBody @Valid AbastecimentoDTO.AbastecimentoRequest request) {
        AbastecimentoDTO.AbastecimentoResponse response = abastecimentoService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
