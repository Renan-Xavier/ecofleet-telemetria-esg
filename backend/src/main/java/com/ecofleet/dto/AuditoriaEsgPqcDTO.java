package com.ecofleet.dto;

import java.math.BigDecimal;

public class AuditoriaEsgPqcDTO {

    public record PayloadAuditoriaEsg(
            String certificadoId,
            String emitidoEmIso,
            String metodologia,
            BigDecimal fatorEmissaoKgCo2ePorLitro,
            Long totalKmRodado,
            BigDecimal totalLitrosDiesel,
            BigDecimal totalEmissoesKgCo2e,
            BigDecimal totalEmissoesToneladasCo2e,
            BigDecimal mediaFrotaKmL,
            long alertasPendentes,
            long abastecimentosNormais,
            long abastecimentosAtencao,
            long abastecimentosCriticos
    ) {}

    public record CertificadoAssinadoResponse(
            PayloadAuditoriaEsg payload,
            String algoritmoAssinatura,
            String assinaturaBase64,
            String hashDocumentoSha256,
            String fingerprintChavePublica
    ) {}

    public record ChavePublicaResponse(
            String algoritmo,
            String padraoNist,
            String chavePublicaBase64,
            String fingerprintSha256
    ) {}

    public record VerificacaoResponse(
            String certificadoId,
            boolean valido,
            String algoritmoAssinatura,
            String fingerprintChavePublica
    ) {}
}
