
package com.ferreteria.apiferreteria.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ferreteria.apiferreteria.entity.EntityUser;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.JwtException;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expiration-ms:3600000}")
    private long expirationMs;

    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(EntityUser user) {

        Date now = new Date();

        Date expiration = new Date(
            now.getTime() + expirationMs
        );

        return Jwts.builder()
            .subject(user.getIdUser())
            .claim("email", user.getEmail())
            .claim("role", user.getRole().name())
            .issuedAt(now)
            .expiration(expiration)
            .signWith(getSigningKey())
            .compact();
    }

    public Claims extractClaims(String token) {

        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    public String extractUserId(String token) {

        return extractClaims(token).getSubject();
    }

    public boolean isTokenValid(
            String token,
            String idUser) {

        try {

            Claims claims = extractClaims(token);

            return idUser.equals(claims.getSubject())
                && claims.getExpiration().after(new Date());

        } catch (JwtException | IllegalArgumentException exception) {

            return false;
        }
    }

    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }
}
