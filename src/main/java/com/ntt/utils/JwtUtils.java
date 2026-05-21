package com.ntt.utils;

import java.util.Date;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@Component
public class JwtUtils {

    private final String secret;
    private final long expirationMs;

    public JwtUtils(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expirationMs) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("jwt.secret phải có ít nhất 32 ký tự");
        }
        this.secret = secret;
        this.expirationMs = expirationMs;
    }

    public String generateToken(String username, String role) throws Exception {
        JWSSigner signer = new MACSigner(secret);

        JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .subject(username)
                .claim("role", role)
                .expirationTime(new Date(System.currentTimeMillis() + expirationMs))
                .issueTime(new Date())
                .build();

        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
        signedJWT.sign(signer);
        return signedJWT.serialize();
    }

    public String extractUsername(String token) throws Exception {
        return parseAndValidate(token).getJWTClaimsSet().getSubject();
    }

    public String extractRole(String token) throws Exception {
        Object role = parseAndValidate(token).getJWTClaimsSet().getClaim("role");
        return role == null ? null : role.toString();
    }

    public boolean isTokenValid(String token) {
        try {
            parseAndValidate(token);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private SignedJWT parseAndValidate(String token) throws Exception {
        SignedJWT signedJWT = SignedJWT.parse(token);
        JWSVerifier verifier = new MACVerifier(secret);

        if (!signedJWT.verify(verifier)) {
            throw new IllegalArgumentException("Invalid JWT signature");
        }

        Date expiration = signedJWT.getJWTClaimsSet().getExpirationTime();
        if (expiration == null || !expiration.after(new Date())) {
            throw new IllegalArgumentException("JWT expired");
        }

        String subject = signedJWT.getJWTClaimsSet().getSubject();
        if (Objects.isNull(subject) || subject.isBlank()) {
            throw new IllegalArgumentException("JWT subject is missing");
        }

        return signedJWT;
    }
}
