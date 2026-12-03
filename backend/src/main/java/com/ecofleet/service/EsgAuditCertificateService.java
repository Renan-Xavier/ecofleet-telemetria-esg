package com.ecofleet.service;

import com.ecofleet.dto.AuditoriaEsgPqcDTO;
import com.ecofleet.dto.DashboardDTO;
import com.ecofleet.security.pqc.CryptoSignerProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class EsgAuditCertificateService {

    private static final String METODOLOGIA_GHG = "GHG Protocol Brasil - Escopo 3 (Diesel S10)";
    private static final BigDecimal FATOR_GHG = new BigDecimal("2.671");

    private final DashboardService dashboardService;
    private final CryptoSignerProvider signerProvider;
    private final ObjectMapper canonicalMapper;

    public EsgAuditCertificateService(
            DashboardService dashboardService,
            CryptoSignerProvider signerProvider
    ) {
        this.dashboardService = dashboardService;
        this.signerProvider = signerProvider;
        this.canonicalMapper = JsonMapper.builder()
                .configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true)
                .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true)
                .build();
    }

    public AuditoriaEsgPqcDTO.CertificadoAssinadoResponse emitirCertificadoAtual() {
        DashboardDTO.ResumoMetricas resumo = dashboardService.obterDadosDashboard().resumo();
        return assinarResumo(resumo);
    }

    public AuditoriaEsgPqcDTO.CertificadoAssinadoResponse assinarResumo(DashboardDTO.ResumoMetricas resumo) {
        AuditoriaEsgPqcDTO.PayloadAuditoriaEsg payload = new AuditoriaEsgPqcDTO.PayloadAuditoriaEsg(
                "ESG-PQC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                Instant.now().toString(),
                METODOLOGIA_GHG,
                FATOR_GHG,
                resumo.totalKmRodado(),
                resumo.totalLitrosDiesel(),
                resumo.totalEmissoesKgCo2e(),
                resumo.totalEmissoesToneladasCo2e(),
                resumo.mediaFrotaKmL(),
                resumo.alertasPendentes(),
                resumo.abastecimentosNormais(),
                resumo.abastecimentosAtencao(),
                resumo.abastecimentosCriticos()
        );

        byte[] canonicalBytes = canonicalizar(payload);
        byte[] signature = signerProvider.sign(canonicalBytes);

        return new AuditoriaEsgPqcDTO.CertificadoAssinadoResponse(
                payload,
                signerProvider.algorithm(),
                Base64.getEncoder().encodeToString(signature),
                sha256Hex(canonicalBytes),
                signerProvider.publicKeyFingerprintSha256()
        );
    }

    public AuditoriaEsgPqcDTO.VerificacaoResponse verificarCertificado(
            AuditoriaEsgPqcDTO.CertificadoAssinadoResponse certificado
    ) {
        if (certificado == null || certificado.payload() == null || certificado.assinaturaBase64() == null) {
            return new AuditoriaEsgPqcDTO.VerificacaoResponse(
                    null,
                    false,
                    signerProvider.algorithm(),
                    signerProvider.publicKeyFingerprintSha256()
            );
        }

        boolean valido = false;
        if (signerProvider.algorithm().equals(certificado.algoritmoAssinatura())) {
            try {
                byte[] canonicalBytes = canonicalizar(certificado.payload());
                byte[] signatureBytes = Base64.getDecoder().decode(certificado.assinaturaBase64());
                boolean hashConfere = sha256Hex(canonicalBytes).equals(certificado.hashDocumentoSha256());
                valido = hashConfere && signerProvider.verify(canonicalBytes, signatureBytes);
            } catch (IllegalArgumentException ignored) {
                valido = false;
            }
        }

        return new AuditoriaEsgPqcDTO.VerificacaoResponse(
                certificado.payload().certificadoId(),
                valido,
                signerProvider.algorithm(),
                signerProvider.publicKeyFingerprintSha256()
        );
    }

    public AuditoriaEsgPqcDTO.ChavePublicaResponse obterChavePublica() {
        return new AuditoriaEsgPqcDTO.ChavePublicaResponse(
                signerProvider.algorithm(),
                "NIST FIPS 204",
                signerProvider.publicKeyBase64(),
                signerProvider.publicKeyFingerprintSha256()
        );
    }

    private byte[] canonicalizar(AuditoriaEsgPqcDTO.PayloadAuditoriaEsg payload) {
        try {
            return canonicalMapper.writeValueAsString(payload).getBytes(StandardCharsets.UTF_8);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao serializar payload de auditoria ESG", e);
        }
    }

    private static String sha256Hex(byte[] data) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
