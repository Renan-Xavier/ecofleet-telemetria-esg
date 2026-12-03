package com.ecofleet.security.pqc;

/**
 * Contrato cripto-agil para assinatura digital de relatorios de auditoria ESG e fraude.
 * Permite alternar algoritmos (ex.: ML-DSA-65, SLH-DSA) sem alterar a regra de negocio.
 */
public interface CryptoSignerProvider {

    String algorithm();

    String publicKeyBase64();

    String publicKeyFingerprintSha256();

    byte[] sign(byte[] message);

    boolean verify(byte[] message, byte[] signature);
}
