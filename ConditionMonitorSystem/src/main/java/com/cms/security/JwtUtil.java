package com.cms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);
    private static final int MIN_HS256_SECRET_BYTES = 32;

    private final String jwtSecret;
    private final long jwtExpirationMs;
    private Key key;

    public JwtUtil(
            @Value("${app.jwt.secret}") String jwtSecret,
            @Value("${app.jwt.expiration-ms}") long jwtExpirationMs
    ) {
        this.jwtSecret = jwtSecret;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    @PostConstruct
    void init() {
        byte[] secretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (secretBytes.length < MIN_HS256_SECRET_BYTES) {
            throw new IllegalStateException("JWT secret must be at least 32 bytes for HS256");
        }
        if (jwtExpirationMs <= 0) {
            throw new IllegalStateException("JWT expiration must be positive");
        }
        key = Keys.hmacShaKeyFor(secretBytes);
        log.info("JWT signing initialized expirationMs={}", jwtExpirationMs);
    }

    public String generateToken(String username, List<String> roles) {
        return generateToken(username, roles, null, null);
    }

    public String generateToken(String username, List<String> roles, Long companyId) {
        return generateToken(username, roles, companyId, null);
    }

    public String generateToken(String username, List<String> roles, Long companyId, LocalDateTime passwordChangedAt) {
        List<String> normalizedRoles = roles.stream()
                .map(AppRole::fromName)
                .map(AppRole::name)
                .toList();

        var builder = Jwts.builder()
                .setSubject(username)
                .claim(SecurityConstants.JWT_ROLES_CLAIM, normalizedRoles)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs));
        if (companyId != null) {
            builder.claim("companyId", companyId);
        }
        if (passwordChangedAt != null) {
            builder.claim("passwordChangedAt", passwordChangedAt.toInstant(ZoneOffset.UTC).toEpochMilli());
        }
        return builder.signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        final Claims claims = extractAllClaims(token);
        return resolver.apply(claims);
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT validation failed reason={}", ex.getClass().getSimpleName());
            return false;
        }
    }
}
