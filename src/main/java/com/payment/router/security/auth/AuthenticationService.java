package com.payment.router.security.auth;

import com.payment.router.model.dto.AuthCredentialsDto;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.HmacUtils;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Date;
import java.util.Map;

/**
 * Service for handling various authentication mechanisms:
 * - JWT Token Generation
 * - HMAC Signature Verification
 * - RSA Signature Verification
 * - Basic Authentication
 * - OAuth2 Token Management
 */
@Slf4j
@Service
public class AuthenticationService {

    /**
     * Generate JWT token
     */
    public String generateJwtToken(AuthCredentialsDto credentials, Map<String, Object> claims) {
        try {
            long now = System.currentTimeMillis();
            Date expiryDate = new Date(now + credentials.getJwtExpirationMs());

            return Jwts.builder()
                    .setClaims(claims)
                    .setIssuedAt(new Date(now))
                    .setExpiration(expiryDate)
                    .setIssuer(credentials.getIssuer())
                    .setSubject(credentials.getSubject())
                    .signWith(SignatureAlgorithm.HS512, credentials.getJwtSecret().getBytes(StandardCharsets.UTF_8))
                    .compact();
        } catch (Exception e) {
            log.error("Error generating JWT token", e);
            throw new RuntimeException("JWT token generation failed", e);
        }
    }

    /**
     * Generate HMAC signature for request verification
     */
    public String generateHmacSignature(String data, String secret, String algorithm) {
        try {
            byte[] signatureBytes;
            switch (algorithm.toUpperCase()) {
                case "HMACSHA256":
                    signatureBytes = HmacUtils.hmacSha256(secret.getBytes(StandardCharsets.UTF_8), 
                                                          data.getBytes(StandardCharsets.UTF_8));
                    break;
                case "HMACSHA512":
                    signatureBytes = HmacUtils.hmacSha512(secret.getBytes(StandardCharsets.UTF_8), 
                                                          data.getBytes(StandardCharsets.UTF_8));
                    break;
                default:
                    signatureBytes = HmacUtils.hmacSha256(secret.getBytes(StandardCharsets.UTF_8), 
                                                          data.getBytes(StandardCharsets.UTF_8));
            }
            return Base64.encodeBase64String(signatureBytes);
        } catch (Exception e) {
            log.error("Error generating HMAC signature", e);
            throw new RuntimeException("HMAC signature generation failed", e);
        }
    }

    /**
     * Verify HMAC signature
     */
    public boolean verifyHmacSignature(String data, String providedSignature, String secret, String algorithm) {
        try {
            String computedSignature = generateHmacSignature(data, secret, algorithm);
            return constantTimeEquals(computedSignature, providedSignature);
        } catch (Exception e) {
            log.error("Error verifying HMAC signature", e);
            return false;
        }
    }

    /**
     * Generate RSA signature
     */
    public String generateRsaSignature(String data, String privateKeyPem) {
        try {
            PrivateKey privateKey = getPrivateKeyFromPem(privateKeyPem);
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(signature.sign());
        } catch (Exception e) {
            log.error("Error generating RSA signature", e);
            throw new RuntimeException("RSA signature generation failed", e);
        }
    }

    /**
     * Verify RSA signature
     */
    public boolean verifyRsaSignature(String data, String signatureBase64, String publicKeyPem) {
        try {
            PublicKey publicKey = getPublicKeyFromPem(publicKeyPem);
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signatureBytes = Base64.decodeBase64(signatureBase64);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            log.error("Error verifying RSA signature", e);
            return false;
        }
    }

    /**
     * Generate Basic Auth header value
     */
    public String generateBasicAuthHeader(String username, String password) {
        String auth = username + ":" + password;
        return "Basic " + Base64.encodeBase64String(auth.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Extract private key from PEM format
     */
    private PrivateKey getPrivateKeyFromPem(String keyPem) throws Exception {
        String cleanKey = keyPem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decodedKey = Base64.decodeBase64(cleanKey);
        PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(decodedKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(spec);
    }

    /**
     * Extract public key from PEM format
     */
    private PublicKey getPublicKeyFromPem(String keyPem) throws Exception {
        String cleanKey = keyPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] decodedKey = Base64.decodeBase64(cleanKey);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(decodedKey);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(spec);
    }

    /**
     * Constant time string comparison to prevent timing attacks
     */
    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}


