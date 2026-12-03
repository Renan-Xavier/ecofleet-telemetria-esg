package com.ecofleet.controller;

import com.ecofleet.dto.AuditoriaEsgPqcDTO;
import com.ecofleet.service.EsgAuditCertificateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auditoria-esg")
public class AuditoriaPqcController {

    private final EsgAuditCertificateService auditCertificateService;

    public AuditoriaPqcController(EsgAuditCertificateService auditCertificateService) {
        this.auditCertificateService = auditCertificateService;
    }

    @GetMapping("/chave-publica")
    public ResponseEntity<AuditoriaEsgPqcDTO.ChavePublicaResponse> obterChavePublica() {
        return ResponseEntity.ok(auditCertificateService.obterChavePublica());
    }

    @GetMapping("/certificado")
    public ResponseEntity<AuditoriaEsgPqcDTO.CertificadoAssinadoResponse> emitirCertificado() {
        return ResponseEntity.ok(auditCertificateService.emitirCertificadoAtual());
    }

    @PostMapping("/verificar")
    public ResponseEntity<AuditoriaEsgPqcDTO.VerificacaoResponse> verificarCertificado(
            @RequestBody AuditoriaEsgPqcDTO.CertificadoAssinadoResponse certificado
    ) {
        return ResponseEntity.ok(auditCertificateService.verificarCertificado(certificado));
    }
}
