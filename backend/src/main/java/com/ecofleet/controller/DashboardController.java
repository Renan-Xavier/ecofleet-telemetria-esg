package com.ecofleet.controller;

import com.ecofleet.dto.DashboardDTO;
import com.ecofleet.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public ResponseEntity<DashboardDTO.DashboardCompleto> obterDados() {
        return ResponseEntity.ok(dashboardService.obterDadosDashboard());
    }

    @GetMapping("/publico")
    public ResponseEntity<DashboardDTO.DashboardCompleto> obterDadosPublicos() {
        return ResponseEntity.ok(dashboardService.obterDadosDashboard());
    }
}
