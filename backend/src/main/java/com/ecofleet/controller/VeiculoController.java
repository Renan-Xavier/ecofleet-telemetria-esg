package com.ecofleet.controller;

import com.ecofleet.dto.VeiculoDTO;
import com.ecofleet.service.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @GetMapping
    public ResponseEntity<List<VeiculoDTO.VeiculoResponse>> listar() {
        return ResponseEntity.ok(veiculoService.listarTodos());
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<VeiculoDTO.VeiculoResponse>> listarAtivos() {
        return ResponseEntity.ok(veiculoService.listarAtivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VeiculoDTO.VeiculoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(veiculoService.toResponse(veiculoService.buscarPorId(id)));
    }

    @PostMapping
    public ResponseEntity<VeiculoDTO.VeiculoResponse> cadastrar(@RequestBody @Valid VeiculoDTO.VeiculoRequest request) {
        VeiculoDTO.VeiculoResponse response = veiculoService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
