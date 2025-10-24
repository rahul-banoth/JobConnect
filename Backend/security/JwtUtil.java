package com.twg.springboot.JobSearchApplication.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    private final String SECRET = "hNfj3YXn3BVXw1F+vXjmh9A6Ur6PV7JvWc0O7fV1pF8=";  // valid Base64

    // Set a long expiration (10 years)
    private final long EXP_MS = 10L * 365 * 24 * 60 * 60 * 1000; // 10 years

    // =============================
    // Generate token with email & role
    // =============================
    public String generateToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXP_MS))
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    // =============================
    // Generate "never-expire" token for job seekers
    // =============================
    public String generateNeverExpireToken(String email, String role) {
        return Jwts.builder()
                .setSubject(email)
                .claim("role", role)
                .setIssuedAt(new Date())
                .signWith(SignatureAlgorithm.HS256, SECRET)
                .compact();
    }

    // =============================
    // Extract username/email
    // =============================
    public String extractUsername(String token) {
        if (token == null) return null;
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Claims claims = parseClaimsAllowExpired(token);
        return claims.getSubject();
    }

    // =============================
    // Extract role
    // =============================
    public String extractRole(String token) {
        if (token == null) return null;
        if (token.startsWith("Bearer ")) token = token.substring(7);
        Claims claims = parseClaimsAllowExpired(token);
        return claims.get("role", String.class);
    }

    // =============================
    // Validate token
    // =============================
    public boolean isTokenValid(String token) {
        try {
            if (token == null) return false;
            if (token.startsWith("Bearer ")) token = token.substring(7);
            Claims claims = parseClaims(token); // normal validation, will throw if expired
            return claims.getExpiration() == null || claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validateToken(String token, String email) {
        try {
            if (token == null) return false;
            if (token.startsWith("Bearer ")) token = token.substring(7);
            Claims claims = parseClaims(token); // normal validation
            return email.equals(claims.getSubject()) &&
                    (claims.getExpiration() == null || claims.getExpiration().after(new Date()));
        } catch (Exception e) {
            return false;
        }
    }

    // =============================
    // Helper to parse claims (throws on expired)
    // =============================
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET)
                .parseClaimsJws(token)
                .getBody();
    }

    // =============================
    // Helper to parse claims but allow expired tokens
    // =============================
    private Claims parseClaimsAllowExpired(String token) {
        try {
            return parseClaims(token);
        } catch (ExpiredJwtException ex) {
            return ex.getClaims(); // return claims even if expired
        }
    }
}
