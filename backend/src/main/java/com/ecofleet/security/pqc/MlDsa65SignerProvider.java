package com.ecofleet.security.pqc;

import org.bouncycastle.jcajce.spec.MLDSAParameterSpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Provedor de assinatura pos-quantica FIPS 204 (ML-DSA-65) via Bouncy Castle.
 * Carrega chaves PKCS#8 / X.509 de variaveis de ambiente quando informadas,
 * ou gera par efemero seguro em ambiente de desenvolvimento/testes.
 */
@Service
public class MlDsa65SignerProvider implements CryptoSignerProvider {

    private static final String ALGORITHM_NAME = "ML-DSA-65";
    private static final String BC_PROVIDER = BouncyCastleProvider.PROVIDER_NAME;

    private final PrivateKey privateKey;
    private final PublicKey publicKey;
    private final String publicKeyB64;
    private final String publicKeyFingerprint;

    public MlDsa65SignerProvider(
            @Value("${api.security.pqc.mldsa.private-key-b64:}") String privateKeyB64,
            @Value("${api.security.pqc.mldsa.public-key-b64:}") String publicKeyB64
    ) {
        ensureBouncyCastleRegistered();
        KeyPair kp = loadOrGenerateKeyPair(privateKeyB64, publicKeyB64);
        this.privateKey = kp.getPrivate();
        this.publicKey = kp.getPublic();
        this.publicKeyB64 = Base64.getEncoder().encodeToString(this.publicKey.getEncoded());
        this.publicKeyFingerprint = sha256Hex(this.publicKey.getEncoded());
    }

    private static void ensureBouncyCastleRegistered() {
        if (Security.getProvider(BC_PROVIDER) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }

    private static KeyPair loadOrGenerateKeyPair(String privB64, String pubB64) {
        try {
            if (privB64 != null && !privB64.isBlank() && pubB64 != null && !pubB64.isBlank()) {
                KeyFactory kf = KeyFactory.getInstance("ML-DSA", BC_PROVIDER);
                PrivateKey priv = kf.generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privB64.trim())));
                PublicKey pub = kf.generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(pubB64.trim())));
                return new KeyPair(pub, priv);
            }
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("ML-DSA", BC_PROVIDER);
            kpg.initialize(MLDSAParameterSpec.ml_dsa_65, new SecureRandom());
            return kpg.generateKeyPair();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao inicializar chaves ML-DSA-65", e);
        }
    }

    private static String sha256Hex(byte[] data) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String algorithm() {
        return ALGORITHM_NAME;
    }

    @Override
    public String publicKeyBase64() {
        return publicKeyB64;
    }

    @Override
    public String publicKeyFingerprintSha256() {
        return publicKeyFingerprint;
    }

    @Override
    public byte[] sign(byte[] message) {
        try {
            Signature signer = Signature.getInstance(ALGORITHM_NAME, BC_PROVIDER);
            signer.initSign(privateKey, new SecureRandom());
            signer.update(message);
            return signer.sign();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Erro ao assinar payload com ML-DSA-65", e);
        }
    }

    @Override
    public boolean verify(byte[] message, byte[] signature) {
        if (message == null || signature == null || signature.length == 0) {
            return false;
        }
        try {
            Signature verifier = Signature.getInstance(ALGORITHM_NAME, BC_PROVIDER);
            verifier.initVerify(publicKey);
            verifier.update(message);
            return verifier.verify(signature);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return false;
        }
    }
}
