package com.cl.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TABLE_NAME = "table";
    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    @Value("${app.security.jwt.issuer:campus-second-hand-zut}")
    private String issuer;

    @Value("${app.security.jwt.secret:ChangeThisJwtSecretForProductionUseOnly123456}")
    private String secret;

    @Value("${app.security.jwt.access-token-minutes:120}")
    private long accessTokenMinutes;

    @Value("${app.security.jwt.refresh-token-days:7}")
    private long refreshTokenDays;

    public String generateAccessToken(JwtUserDetails userDetails) {
        return createToken(userDetails, ACCESS_TOKEN, Instant.now().plus(accessTokenMinutes, ChronoUnit.MINUTES));
    }

    public String generateRefreshToken(JwtUserDetails userDetails) {
        return createToken(userDetails, REFRESH_TOKEN, Instant.now().plus(refreshTokenDays, ChronoUnit.DAYS));
    }

    public Authentication getAuthentication(String token) {
        JwtUserDetails userDetails = getUserFromAccessToken(token);
        if (userDetails == null) {
            return null;
        }
        return new UsernamePasswordAuthenticationToken(userDetails, token, userDetails.getAuthorities());
    }

    public JwtUserDetails getUserFromAccessToken(String token) {
        return parseToken(token, ACCESS_TOKEN);
    }

    public JwtUserDetails getUserFromRefreshToken(String token) {
        return parseToken(token, REFRESH_TOKEN);
    }

    public JwtUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof JwtUserDetails) {
            return (JwtUserDetails) authentication.getPrincipal();
        }
        return null;
    }

    private String createToken(JwtUserDetails userDetails, String tokenType, Instant expiresAt) {
        Instant now = Instant.now();
        return Jwts.builder()
            .setIssuer(issuer)
            .setSubject(userDetails.getUsername())
            .claim(CLAIM_USER_ID, userDetails.getUserId())
            .claim(CLAIM_ROLE, userDetails.getRole())
            .claim(CLAIM_TABLE_NAME, userDetails.getTableName())
            .claim(CLAIM_TOKEN_TYPE, tokenType)
            .setIssuedAt(Date.from(now))
            .setExpiration(Date.from(expiresAt))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    private JwtUserDetails parseToken(String token, String expectedType) {
        if (StringUtils.isBlank(token)) {
            return null;
        }
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .requireIssuer(issuer)
                .build()
                .parseClaimsJws(token);
            Claims claims = claimsJws.getBody();
            String tokenType = claims.get(CLAIM_TOKEN_TYPE, String.class);
            if (!StringUtils.equals(expectedType, tokenType)) {
                return null;
            }
            Number userId = claims.get(CLAIM_USER_ID, Number.class);
            String username = claims.getSubject();
            String role = claims.get(CLAIM_ROLE, String.class);
            String tableName = claims.get(CLAIM_TABLE_NAME, String.class);
            if (userId == null || StringUtils.isBlank(username) || StringUtils.isBlank(tableName)) {
                return null;
            }
            return new JwtUserDetails(userId.longValue(), username, role, tableName);
        } catch (Exception ex) {
            return null;
        }
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
}
