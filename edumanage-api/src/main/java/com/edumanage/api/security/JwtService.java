package com.edumanage.api.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expiration;

    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    public String generar(String username) {
        long now = System.currentTimeMillis();
        return Jwts.builder().subject(username).issuedAt(new Date(now)).expiration(new Date(now + expiration)).signWith(key).compact();
    }

    public String obtenerUsuario(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }

    public boolean valido(String token) {
        try {
            return obtenerUsuario(token) != null;
        } catch (Exception e) {
            return false;
        }
    }
}
