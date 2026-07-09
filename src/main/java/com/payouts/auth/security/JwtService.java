package com.payouts.auth.security;

import com.payouts.auth.dto.TokenResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long accessTokenExpireMinutes;
    private final long refreshTokenExpireDays;

    public JwtService(
            @Value("${security.jwt.secret-key}") String secretKey,
            @Value("${security.jwt.access-token-expire-minutes:30}") long accessTokenExpireMinutes,
            @Value("${security.jwt.refresh-token-expire-days:7}") long refreshTokenExpireDays
    ) {
        // SECRET_KEY в .env хранится как обычная строка (не base64), поэтому берём её байты напрямую,
        // как это делает python-jose с HS256.
        this.signingKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpireMinutes = accessTokenExpireMinutes;
        this.refreshTokenExpireDays = refreshTokenExpireDays;
    }

    public TokenResponse createTokens(Long subject) {
        Instant now = Instant.now();

        String access = Jwts.builder()
                .subject(String.valueOf(subject))
                .claim("type", "access")
                .expiration(Date.from(now.plus(accessTokenExpireMinutes, ChronoUnit.MINUTES)))
                .signWith(signingKey)
                .compact();

        String refresh = Jwts.builder()
                .subject(String.valueOf(subject))
                .claim("type", "refresh")
                .expiration(Date.from(now.plus(refreshTokenExpireDays, ChronoUnit.DAYS)))
                .signWith(signingKey)
                .compact();

        return new TokenResponse(refresh, access);
    }


    public Long parseAccessTokenSubject(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        if (!"access".equals(claims.get("type", String.class))) {
            throw new JwtException("Invalid token type");
        }

        return Long.parseLong(claims.getSubject());
    }
}
