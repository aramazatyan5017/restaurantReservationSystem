package com.teamsolutions.restaurantapp.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * @author aram.azatyan | 3/9/2026 2:22 PM
 */
@Component
public class JwtTokenProvider {

    @Value( "${app.jwt.secret}")
    private String jwtSecret;

    @Value( "${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public String generateToken(Long userId, String email, String role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                   .subject(String.valueOf(userId))
                   .claim("email", email)
                   .claim("role", role)
                   .issuedAt(now)
                   .expiration(expiry)
                   .signWith(secretKey)
                   .compact();
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token).getPayload();
        return Long.parseLong(claims.getSubject());
    }

    public boolean validateToken(String jwtToken) {
        try {
            parseToken(jwtToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Jws<Claims> parseToken(String jwtToken) {
        return Jwts.parser()
                   .verifyWith(secretKey)
                   .build()
                   .parseSignedClaims(jwtToken);
    }
}
