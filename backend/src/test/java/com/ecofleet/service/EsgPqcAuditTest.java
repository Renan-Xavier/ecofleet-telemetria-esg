package com.ecofleet.service;

import com.ecofleet.dto.AuditoriaEsgPqcDTO;
import com.ecofleet.dto.DashboardDTO;
import com.ecofleet.security.pqc.MlDsa65SignerProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class EsgPqcAuditTest {

    private MlDsa65SignerProvider signerProvider;
    private EsgAuditCertificateService certificateService;

    @BeforeEach
    void setUp() {
        signerProvider = new MlDsa65SignerProvider("", "");
        certificateService = new EsgAuditCertificateService(null, signerProvider);
    }

    private DashboardDTO.ResumoMetricas criarResumoExemplo() {
        return new DashboardDTO.ResumoMetricas(
                148500L,
                new BigDecimal("42300.50"),
                new BigDecimal("258033.05"),
                new BigDecimal("112984.64"),
                new BigDecimal("112.9846"),
                new BigDecimal("3.51"),
                12L,
                2L,
                84L,
                5L,
                2L
        );
    }

    @Test
    @DisplayName("Deve assinar e verificar certificado ESG com ML-DSA-65 (NIST FIPS 204)")
    void deveAssinarEVerificarCertificadoEsgComMlDsa65() {
        AuditoriaEsgPqcDTO.CertificadoAssinadoResponse cert = certificateService.assinarResumo(criarResumoExemplo());

        assertEquals("ML-DSA-65", cert.algoritmoAssinatura());
        assertEquals(3309, Base64.getDecoder().decode(cert.assinaturaBase64()).length);

        AuditoriaEsgPqcDTO.VerificacaoResponse verificacao = certificateService.verificarCertificado(cert);
        assertTrue(verificacao.valido());
        assertEquals("ML-DSA-65", verificacao.algoritmoAssinatura());
    }

    @Test
    @DisplayName("Deve rejeitar certificado caso emissoes de CO2e ou fraudes sejam adulteradas (anti-greenwashing)")
    void deveRejeitarAdulteracaoDeEmissoesOuFraudes() {
        AuditoriaEsgPqcDTO.CertificadoAssinadoResponse cert = certificateService.assinarResumo(criarResumoExemplo());
        AuditoriaEsgPqcDTO.PayloadAuditoriaEsg original = cert.payload();

        // Tentativa de reduzir emissoes de CO2e e zerar abastecimentos criticos (fraude)
        AuditoriaEsgPqcDTO.PayloadAuditoriaEsg adulterado = new AuditoriaEsgPqcDTO.PayloadAuditoriaEsg(
                original.certificadoId(),
                original.emitidoEmIso(),
                original.metodologia(),
                original.fatorEmissaoKgCo2ePorLitro(),
                original.totalKmRodado(),
                original.totalLitrosDiesel(),
                new BigDecimal("50000.00"),
                new BigDecimal("50.0000"),
                original.mediaFrotaKmL(),
                0L,
                original.abastecimentosNormais(),
                original.abastecimentosAtencao(),
                0L
        );

        AuditoriaEsgPqcDTO.CertificadoAssinadoResponse certAdulterado =
                new AuditoriaEsgPqcDTO.CertificadoAssinadoResponse(
                        adulterado,
                        cert.algoritmoAssinatura(),
                        cert.assinaturaBase64(),
                        cert.hashDocumentoSha256(),
                        cert.fingerprintChavePublica()
                );

        assertFalse(certificateService.verificarCertificado(certAdulterado).valido());
    }

    @Test
    @DisplayName("Deve rejeitar certificado verificado por outra chave publica ML-DSA-65")
    void deveRejeitarAssinaturaDeOutraChave() {
        AuditoriaEsgPqcDTO.CertificadoAssinadoResponse cert = certificateService.assinarResumo(criarResumoExemplo());

        MlDsa65SignerProvider outraChave = new MlDsa65SignerProvider("", "");
        EsgAuditCertificateService outroServico = new EsgAuditCertificateService(null, outraChave);

        assertFalse(outroServico.verificarCertificado(cert).valido());
    }
}
