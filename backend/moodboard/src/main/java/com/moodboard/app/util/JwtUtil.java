package com.moodboard.app.util;

import com.moodboard.app.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    @Value("${jwt.remember-expiration-ms}")
    private long rememberExpirationMs;

    /** Falha ao iniciar se o segredo estiver ausente, curto ou for o valor de exemplo do repositório. */
    @PostConstruct
    void validateSecret() {
        if (secret == null || secret.length() < 32 || secret.startsWith("troque-este-valor")) {
            throw new IllegalStateException(
                    "JWT_SECRET ausente ou fraco: defina um segredo aleatório com pelo menos 32 caracteres.");
        }
    }

    public String generateToken(User user) {
        return generateToken(user, false);
    }

    /** remember = true gera um token de longa duração ("lembrar de mim"). */
    public String generateToken(User user, boolean remember) {
        long lifetime = remember ? rememberExpirationMs : expirationMs;
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("userId", user.getId())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + lifetime))
                .signWith(key)
                .compact();
    }

    public Claims validateToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
